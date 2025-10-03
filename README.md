GenKey:
> keytool -genkeypair -alias lan-socket-chat -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore keystore.p12 -validity 3650 -storepass changeit -dname "CN=localhost, OU=Auto, O=Auto, L=HN, ST=HN, C=VN"

Run project:
> mvn spring-boot:run

1. Open url: https://localhost:3000
2. Input Username
3. Input Pass Room
* Chỉ khi cùng pass room thì message chat mới hiển thị.

SHA256
# lan-socket-chat-public
