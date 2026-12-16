package com.parabank.utilities.helpers;

import com.parabank.models.response.AccountResponse;
import com.parabank.models.response.TransactionResponse;
import com.parabank.services.AccountsServices;
import com.parabank.services.CustomerServices;
import com.parabank.utilities.enums.AccountType;
import io.restassured.response.Response;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HelperMethods {

    private HelperMethods(){}

    public static String convertDateToLocalDateS(String date){
        //From Unix epoch to date
        long millis = Long.parseLong(date);
        //System.out.println(day);
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
    public static LocalDate convertDateToLocalDate(String date){
        //From Unix epoch to date
        long millis = Long.parseLong(date);
        //System.out.println(day);
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }
}
