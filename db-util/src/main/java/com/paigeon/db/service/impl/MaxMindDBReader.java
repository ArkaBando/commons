package com.paigeon.db.service.impl;

import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import com.maxmind.geoip2.record.City;
import com.maxmind.geoip2.record.Continent;
import com.maxmind.geoip2.record.Country;
import com.maxmind.geoip2.record.Subdivision;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.File;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URL;

@Getter
@Slf4j
@Service
public class MaxMindDBReader {

    private DatabaseReader cityDBReader;
    private DatabaseReader countryDBReader;
    private DatabaseReader asnReader;

    @SneakyThrows
    public MaxMindDBReader(){
        InputStream countryStream = MaxMindDBReader.class.getClassLoader().getResourceAsStream("GeoLite2-Country.mmdb");
        InputStream cityStream = MaxMindDBReader.class.getClassLoader().getResourceAsStream("GeoLite2-City.mmdb");
        InputStream asnStream = MaxMindDBReader.class.getClassLoader().getResourceAsStream("GeoLite2-ASN.mmdb");
        if(!ObjectUtils.isEmpty(countryStream)){

             countryDBReader = new DatabaseReader.Builder(countryStream).build();
            log.info("countryDB Reader initialized");
        } else {
            log.error("error loading country max mind db : {}",countryStream);
        }

        if(!ObjectUtils.isEmpty(cityStream)){
            cityDBReader = new DatabaseReader.Builder(cityStream).build();
            log.info("cityDB Reader initialized");
        } else {
            log.error("error loading city max mind db : {}",cityStream);
        }

        if(!ObjectUtils.isEmpty(asnStream)){
            asnReader = new DatabaseReader.Builder(asnStream).build();
            log.info("cityDB Reader initialized");
        } else {
            log.error("error loading city max mind db : {}",asnStream);
        }
    }


    @SneakyThrows
    public static void main(String[] args) {
        String fileName = "GeoLite2-City.mmdb"; // File located in src/main/resources
        URL fileUrl = MaxMindDBReader.class.getClassLoader().getResource(fileName);
     if (fileUrl != null) {
         File file = new File(fileUrl.getFile());
         DatabaseReader reader = new DatabaseReader.Builder(file).build();
         InetAddress ipAddress = InetAddress.getByName("49.206.131.35");
         System.out.println(reader.city(ipAddress).getLeastSpecificSubdivision().getName());

     }
    }

    @SneakyThrows
     public Continent getContinent(String ipAddress){
         return countryDBReader.country(InetAddress.getByName(ipAddress)).getContinent();
    }

    @SneakyThrows
    public Country getCountry(String ipAddress){
        return countryDBReader.country(InetAddress.getByName(ipAddress)).getCountry();
    }

    @SneakyThrows
    public City getCity(String ipAddress){
        return cityDBReader.city(InetAddress.getByName(ipAddress)).getCity();
    }

    @SneakyThrows
    public Subdivision getState(String ipAddress){
        return cityDBReader.city(InetAddress.getByName(ipAddress)).getLeastSpecificSubdivision();
    }

    @SneakyThrows
    public String city(String ipAddress){
        return String.valueOf(cityDBReader.city(InetAddress.getByName(ipAddress)));
    }


}
