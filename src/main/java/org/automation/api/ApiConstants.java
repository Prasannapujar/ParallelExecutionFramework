package org.automation.api;

import org.automation.utils.ConfigReader;

public class ApiConstants {

    public static  String BASE_URI ;
    public static  String BASE_PATH ;
    static
    {
        String env= ConfigReader.getProperty("execution.environment");
        BASE_PATH=ConfigReader.getProperty(env+".api.base.path");
    }
    // Account related API endpoints
    public static String ACCOUNT_USER="/Account/"+BASE_PATH+"/User";
    public static String ACCOUNT_GENRATE_TOKEN="/Account/"+BASE_PATH+"/GenerateToken";
    public static String ACCOUNT_Authorized="/Account/"+BASE_PATH+"/Authorized";

    // Bookstore related API endpoints
    public static String BOOKS="/BookStore/"+BASE_PATH+"/Books";
    public static String BOOK="/BookStore/"+BASE_PATH+"/Book";
    public static String BOOK_ISBN="/BookStore/"+BASE_PATH+"/Book?ISBN=";



}
