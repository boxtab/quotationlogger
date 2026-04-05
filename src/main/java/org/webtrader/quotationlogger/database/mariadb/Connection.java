package org.webtrader.quotationlogger.database.mariadb;

import org.webtrader.quotationlogger.config.Config;

abstract public class Connection
{
    public static java.sql.Connection createInstance() throws Exception
    {
        try
        {
            return java.sql.DriverManager.getConnection( createURL() );
        }
        catch( Throwable e )
        {
            throw new Exception( "unable to connect to database", e );
        }
    }

    private static String createURL() throws Exception
    {
        Config config = getConfig();

        try
        {
            return
                    "jdbc:mariadb://" +
                            config.getProperty( "DATABASE_HOST" ) +
                            ":" + config.getProperty( "DATABASE_PORT" ) +
                            "/" + config.getProperty( "DATABASE_NAME" ) +
                            "?user=" + config.getProperty( "DATABASE_USERNAME" ) +
                            "&password=" + config.getProperty( "DATABASE_PASSWORD" );
        }
        catch( Exception e )
        {
            throw new Exception( "unable to get config properties", e );
        }
    }

    private static Config getConfig() throws Exception
    {
        try
        {
            return Config.getConfig();
        }
        catch( Exception e )
        {
            throw new Exception( "unable to get Config", e );
        }
    }
}
