package com.example.publickeypinning;
import okhttp3.CertificatePinner;
import okhttp3.OkHttpClient;

public class SSLPinning {

    // echo | openssl s_client -connect ecc384.badssl.com:443 | openssl x509 > ecc384.pem -> geçici sertifika alır
    // openssl x509 -in ecc384.pem -pubkey -noout  | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | openssl enc -base64 -> geçici sertifakanın hash ini alır
    public static OkHttpClient getPinnedHttpClient(String hostname) {
        CertificatePinner certificatePinner = new CertificatePinner.Builder()
                .add(hostname, "sha256/Oj5LWt1SpS1jxaewVpKjyvQDYr7zr47B88H4qfHRZtw=")
                .build();

        return new OkHttpClient.Builder()
                .certificatePinner(certificatePinner)
                .build();
    }
}