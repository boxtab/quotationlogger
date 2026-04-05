package org.webtrader.quotationlogger;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.webtrader.quotationlogger.config.Config;
import java.net.URI;
import java.net.URISyntaxException;

public class ScheduleInformer extends WebSocketClient
{
    final private static String SCHEDULEINFORMER_HOST = Config.getConfig().getProperty( "SCHEDULEINFORMER_HOST" );
    final private static String SCHEDULEINFORMER_PORT = Config.getConfig().getProperty( "SCHEDULEINFORMER_PORT" );

    final private ScheduleInformerObserver scheduleInformerObserver;

    ScheduleInformer( ScheduleInformerObserver scheduleInformerObserver )
    {
        super( createURI() );

        this.scheduleInformerObserver = scheduleInformerObserver;
    }

    private static URI createURI()
    {
        try
        {
            return new URI( createURIString() );
        }
        catch( URISyntaxException e )
        {
            throw new RuntimeException( "unable to create URI instance", e );
        }
    }

    private static String createURIString()
    {
        return "ws://" + SCHEDULEINFORMER_HOST + ":" + SCHEDULEINFORMER_PORT + "/";
    }

        @Override
    public void onOpen( ServerHandshake serverHandshake )
    {
        this.scheduleInformerObserver.onScheduleInformerConnectionOpen( serverHandshake );
    }

    @Override
    public void onMessage( String message )
    {
        this.scheduleInformerObserver.onScheduleInformerMessageRecieve( message );
    }

    @Override
    public void onClose( int closeCode, String closeReason, boolean isClosedRemotely )
    {
        this.scheduleInformerObserver.onScheduleInformerConnectionClose( closeCode, closeReason, isClosedRemotely );
    }

    @Override
    public void onError( Exception error )
    {
        this.scheduleInformerObserver.onScheduleInformerError( error );
    }
}
