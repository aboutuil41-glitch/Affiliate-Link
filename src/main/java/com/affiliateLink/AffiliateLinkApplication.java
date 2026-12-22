package com.affiliateLink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.HashMap;
import java.util.Map;

@ConfigurationPropertiesScan
@SpringBootApplication
@EnableAsync
public class AffiliateLinkApplication {

	public static void main(String[] args) {
		SpringApplication.run(AffiliateLinkApplication.class, args);

//		int[] numbers = {10, 5, 3, 4, 3, 5, 6};
//
//		System.out.println(somme(numbers));
	}

//	public static Map<String, Long> somme(int[] nums){
//		Map<String, Long> num = new HashMap<>();
//		num.put("pair", 0L);
//		num.put("impair", 0L);
//
//		for (int numb : nums) {
//			if (numb % 2 == 0) {
//				num.put("pair", num.get("pair") + numb);
//				continue;
//			}
//
//			num.put("impair", num.get("impair") + numb);
//		}
//
//		return num;
//	}
}
