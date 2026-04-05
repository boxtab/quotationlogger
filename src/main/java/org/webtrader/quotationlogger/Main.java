package org.webtrader.quotationlogger;

public class Main
{
    public static void main( String[] args )
    {
        QuotationLogger quotationLogger;

        try
        {
            quotationLogger = new QuotationLogger();
        }
        catch( Exception e )
        {
            throw new RuntimeException( "unable to create QuotationLogger instance", e );
        }

        try
        {
            quotationLogger.start();
        }
        catch( Exception e )
        {
            throw new RuntimeException( "QuotationLogger process error occurred", e );
        }
    }
}
