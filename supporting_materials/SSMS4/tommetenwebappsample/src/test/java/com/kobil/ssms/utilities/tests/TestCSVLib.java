package com.kobil.ssms.utilities.tests;

import java.io.IOException;

import com.csvreader.CsvReader;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 *
 */
public class TestCSVLib {

	public static void main(String[] args) throws IOException{
		CsvReader reader = new CsvReader("etc/user_csv.csv",';');
		while(reader.readRecord()){
			System.out.println(reader.get(0)+";size:"+reader.getValues().length);
			if(reader.get(0).equalsIgnoreCase("")){
				System.out.println("empty");
			}
		}
	}
}
