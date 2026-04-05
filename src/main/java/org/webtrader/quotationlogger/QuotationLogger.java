package org.webtrader.quotationlogger;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONObject;
import org.webtrader.quotationlogger.log.Log;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.webtrader.quotationlogger.log.LogConsole;

public class QuotationLogger implements QuotationInformerObserver, ScheduleInformerObserver
{
    final private static int DATABASE_CONNECT_RETRY_INTERVAL = 5_000;
    final private static long INFORMER_CONNECT_RETRY_INTERVAL = 30_000;

    final private static String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    final private static String DATABASE_TABLE_NAME_QUOTE = "quote";

    final private SimpleDateFormat dateFormatter;

    Connection databaseConnection;

    public QuotationLogger()
    {
        this.dateFormatter = new SimpleDateFormat( DATETIME_FORMAT );
    }

    public void start()
    {
        this.connectDatabase();
        this.connectQuotationInformer();
        this.connectScheduleInformer();
    }

    private void connectDatabase()
    {
        LogConsole.print( "trying to connect database..." );

        try
        {
            this.databaseConnection = org.webtrader.quotationlogger.database.mariadb.Connection.createInstance();

            Log.write( "database connection OK" );
        }
        catch( Exception e )
        {
            Log.write( e.getMessage() + ": " + e.getCause().getMessage() );

            this.reconnectToDatabase();
        }
    }

    private void reconnectToDatabase()
    {
        Timer timer    = new Timer();
        TimerTask task = new TimerTask()
        {
            @Override
            public void run()
            {
                connectDatabase();
            }
        };

        timer.schedule( task, DATABASE_CONNECT_RETRY_INTERVAL );
    }

    private void connectQuotationInformer()
    {
        LogConsole.print( "trying to connect QuotationInformer..." );

        WebSocketClient quotationInformerClient = new QuotationInformer( this );
        quotationInformerClient.connect();
    }

    private void reconnectQuotationInformer()
    {
        Timer timer    = new Timer();
        TimerTask task = new TimerTask()
        {
            @Override
            public void run()
            {
                connectQuotationInformer();
            }
        };

        timer.schedule( task, INFORMER_CONNECT_RETRY_INTERVAL );
    }

    private void connectScheduleInformer()
    {
        LogConsole.print( "trying to connect ScheduleInformer..." );

        WebSocketClient scheduleInformerClient = new ScheduleInformer( this );
        scheduleInformerClient.connect();
    }

    private void reconnectScheduleInformer()
    {
        Timer timer    = new Timer();
        TimerTask task = new TimerTask()
        {
            @Override
            public void run()
            {
                connectScheduleInformer();
            }
        };

        timer.schedule( task, INFORMER_CONNECT_RETRY_INTERVAL );
    }

    @Override
    public void onQuotationInformerConnectionOpen( ServerHandshake serverHandshake )
    {
        Log.write( "QuotationInformer connection OK" );
    }

    @Override
    public synchronized void onQuotationInformerMessageReceive( String message )
    {
        try
        {
            this.writeQuoteToDatabase( this.decodeMessage( message ) );
        }
        catch( Exception e )
        {
            LogConsole.print( "unable to write quotation to database" + e.getMessage() );
//            throw new RuntimeException( "unable to write quotation to database", e );
        }
    }

    @Override
    public void onQuotationInformerConnectionClose( int closeCode, String closeReason, boolean isClosedRemotely )
    {
        Log.write(
                this.createMessageWithReason( "QuotationInformer connection CLOSED", closeReason )
        );

        this.reconnectQuotationInformer();
    }

    @Override
    public void onQuotationInformerError( Exception error )
    {
        Log.write(
                this.createMessageWithReason( "QuotationInformer connection CLOSED", error.getMessage() )
        );
    }

    private String createMessageWithReason( String message, String reason )
    {
        if ( reason.isBlank() )
        {
            return message;
        }

        return message + ": " + reason;
    }

    private JSONObject decodeMessage( String message )
    {
        return new JSONObject( message );
    }

    private void writeQuoteToDatabase( JSONObject quote )
    {
        String sql = """
UPDATE
    `%s`
SET
    `bid_price` = ?,
    `ask_price` = ?,
    `updated_at`= ?
WHERE
    `symbol` = ?
""".formatted( DATABASE_TABLE_NAME_QUOTE );

        String timestamp = this.dateFormatter.format( new Date() );

        try
        {
            PreparedStatement stmt = this.databaseConnection.prepareStatement( sql );

            /**
             * !!! ATTENTION !!!
             *
             * these keys are defined by QuotationInformer
             */
            stmt.setString( 1, quote.get( "bid_price" ).toString() );
            stmt.setString( 2, quote.get( "ask_price" ).toString() );
            stmt.setString( 3, timestamp );
            stmt.setString( 4, quote.get( "symbol" ).toString() );

            stmt.execute();
        }
        catch( SQLNonTransientConnectionException e )
        {
            Log.write( "database connection error: " + e.getMessage() );

            this.connectDatabase();
        }
        catch( SQLException e )
        {
            Log.write( "SQL insert error occurred: " + e.getMessage() );
        }
    }

    @Override
    public void onScheduleInformerConnectionOpen( ServerHandshake serverHandshake )
    {
        Log.write( "ScheduleInformer connection OK" );
    }

    @Override
    public synchronized void onScheduleInformerMessageRecieve( String message )
    {
        try
        {
            this.writeScheduleToDatabase( this.decodeMessage( message ) );
        }
        catch( Exception e )
        {
            throw new RuntimeException( "unable to write schedule to database", e );
        }
    }

    private void writeScheduleToDatabase( JSONObject schedule )
    {
        String sql = """
UPDATE
    `%s`
SET
    `is_trading` = ?
WHERE
    `symbol` = ?
""".formatted( DATABASE_TABLE_NAME_QUOTE );

        try
        {
            PreparedStatement stmt = this.databaseConnection.prepareStatement( sql );

            /**
             * !!! ATTENTION !!!
             *
             * these keys are defined by QuotationInformer
             */
            int is_trading = schedule.getBoolean( "trading_status" ) ? 1 : 0;
            stmt.setInt( 1, is_trading );
            stmt.setString( 2, schedule.get( "symbol" ).toString() );

            stmt.execute();
        }
        catch( SQLNonTransientConnectionException e )
        {
            Log.write( "database connection error: " + e.getMessage() );

            this.connectDatabase();
        }
        catch( SQLException e )
        {
            Log.write( "SQL update error occurred: " + e.getMessage() );
        }
    }

    @Override
    public void onScheduleInformerConnectionClose( int closeCode, String closeReason, boolean isClosedRemotely )
    {
        LogConsole.print(
                this.createMessageWithReason( "ScheduleInformer connection CLOSED", closeReason )
        );

        this.reconnectScheduleInformer();
    }

    @Override
    public void onScheduleInformerError( Exception error )
    {
        Log.write(
                this.createMessageWithReason( "ScheduleInformer connection CLOSED", error.getMessage() )
        );
    }
}
