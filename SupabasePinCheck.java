import java.net.Socket;
import javax.net.ssl.*;
import java.security.MessageDigest;
import java.security.cert.Certificate;
import java.util.Base64;

public class SupabasePinCheck {
    public static void main(String[] args) throws Exception {
        String host = "kwglzrrtjukqjdwzcprn.supabase.co";

        SSLSocketFactory factory =
            (SSLSocketFactory) SSLSocketFactory.getDefault();

        try (SSLSocket socket =
                 (SSLSocket) factory.createSocket(host, 443)) {

            SSLParameters params = socket.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            socket.setSSLParameters(params);
            socket.startHandshake();

            Certificate[] chain =
                socket.getSession().getPeerCertificates();

            for (int i = 0; i < chain.length; i++) {
                byte[] publicKey = chain[i].getPublicKey().getEncoded();
                byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(publicKey);

                System.out.println("Certificate " + (i + 1));
                System.out.println("Subject: " +
                    ((java.security.cert.X509Certificate) chain[i])
                    .getSubjectX500Principal());
                System.out.println("SPKI SHA-256: " +
                    Base64.getEncoder().encodeToString(hash));
                System.out.println();
            }
        }
    }
}
