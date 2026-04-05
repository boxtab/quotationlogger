package org.webtrader.quotationlogger;

import java.net.URI;
import java.net.URISyntaxException;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.webtrader.quotationlogger.config.Config;

public class QuotationInformer extends WebSocketClient
{
    final private static String QUOTATIONINFORMER_HOST = Config.getConfig().getProperty( "QUOTATIONINFORMER_HOST" );
    final private static String QUOTATIONINFORMER_PORT = Config.getConfig().getProperty( "QUOTATIONINFORMER_PORT" );

    final private QuotationInformerObserver quotationInformerObserver;

    QuotationInformer( QuotationInformerObserver quotationInformerObserver )
    {
        super( createURI() );

        this.quotationInformerObserver = quotationInformerObserver;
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
        return "ws://" + QUOTATIONINFORMER_HOST + ":" + QUOTATIONINFORMER_PORT + "/";
    }

    @Override
    public void onOpen( ServerHandshake serverHandshake )
    {
        this.quotationInformerObserver.onQuotationInformerConnectionOpen( serverHandshake );
    }

    @Override
    public void onMessage( String message )
    {
        this.quotationInformerObserver.onQuotationInformerMessageReceive( message );
    }

    @Override
    public void onClose( int closeCode, String closeReason, boolean isClosedRemotely )
    {
        this.quotationInformerObserver.onQuotationInformerConnectionClose( closeCode, closeReason, isClosedRemotely );
    }

    @Override
    public void onError( Exception error )
    {
        this.quotationInformerObserver.onQuotationInformerError( error );
    }
}
