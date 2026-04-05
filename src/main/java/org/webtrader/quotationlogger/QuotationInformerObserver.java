package org.webtrader.quotationlogger;

import org.java_websocket.handshake.ServerHandshake;

public interface QuotationInformerObserver
{
    void onQuotationInformerConnectionOpen( ServerHandshake serverHandshake );
    void onQuotationInformerMessageReceive(String message );
    void onQuotationInformerConnectionClose( int closeCode, String closeReason, boolean isClosedRemotely );
    void onQuotationInformerError( Exception error );
}
