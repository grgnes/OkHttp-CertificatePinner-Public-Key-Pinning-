## Public Key Pinning ile Güvenli Bağlantı

Bu örnekte, OkHttp kullanarak `ecc384.badssl.com` sunucusuna yapılan HTTPS bağlantısında **public key pinning** yöntemi uygulanmaktadır. Sunucunun public key’inin SHA-256 hash değeri ile gelen sertifika doğrulanır. Eğer hash değerleri eşleşirse bağlantı güvenli kabul edilip devam eder, aksi takdirde `SSLPeerUnverifiedException` hatası fırlatılarak bağlantı engellenir. Böylece, sertifika sahteciliği ve MITM saldırılarına karşı ekstra bir güvenlik katmanı sağlanır.

Mainactivity’de öncelikle bir hostname alır.

```java
public static final String HOSTNAME = "ecc384.badssl.com";
```

Aldığı hostname için önceden tanımlanmış public key pinning ile güvenli bir HTTP istemcisi (OkHttpClient) oluşturur.

```java
OkHttpClient client = SSLPinning.getPinnedHttpClient(HOSTNAME);
```

Bu hostname ‘e get isteği gönderir.

```java
Request request = new Request.Builder()
                .url("https://" + HOSTNAME)
                .build();
```

İstek gönderilir ve asekron olarak yanıtı bekler. Eğer bağlantı kurulamazsa, SSL hatası varsa veya başka bir I/O sorunu çıkarsa bu blok çalışır.

```java
client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }
```

Sunucudan başarılı bir yanıt geldiyse bu blok çalışır. response.body().string() ileyanıt gövdesi okunur ve yazdırılır.

```java
 public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    System.out.println(responseData);
                }
```

Pinning yapılan class’ına gelecek olursak,

- echo | openssl s_client -connect ecc384.badssl.com:443 | openssl x509 > ecc384.pem -> geçici sertifika alınır.
- openssl x509 -in ecc384.pem -pubkey -noout  | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | openssl enc -base64 -> geçici sertifakanın public key’nin hash'alınır.

CertificatePinner kullanarak, hostname için public key pinning yapılandırması oluşturulur ve beklenen public key SHA-256 hash’i belirtilir.

```java
public class SSLPinning {
    public static OkHttpClient getPinnedHttpClient(String hostname) {
        CertificatePinner certificatePinner = new CertificatePinner.Builder()
                .add(hostname, "sha256/Oj5LWt1SpS1jxaewVpKjyvQDYr7zr47B88H4qfHRZtw=")
                .build();
```

Son olarakta OkHttp nesnesi oluşturulur ve CertificatePinner client’a atanır.

```java
return new OkHttpClient.Builder()
                .certificatePinner(certificatePinner)
                .build();
```

Böylece oluşturulan OkHttpClient, sadece bu hash’e sahip sertifikaya sahip sunucularla güvenli şekilde iletişim kurar.