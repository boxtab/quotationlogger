package org.webtrader.quotationlogger;

import org.java_websocket.handshake.ServerHandshake;

public interface ScheduleInformerObserver
{
    void onScheduleInformerConnectionOpen( ServerHandshake serverHandshake );
    void onScheduleInformerMessageRecieve( String message );
    void onScheduleInformerConnectionClose( int closeCode, String closeReason, boolean isClosedRemotely );
    void onScheduleInformerError( Exception error );
}
