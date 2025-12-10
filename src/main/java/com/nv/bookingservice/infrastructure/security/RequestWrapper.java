package com.nv.bookingservice.infrastructure.security;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.*;

@Getter
@Slf4j
public class RequestWrapper extends HttpServletRequestWrapper {

    private String body;
    public RequestWrapper(HttpServletRequest request) {
        super(request);

        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader bufferedReader = null;

        try {
            InputStream inputStream = request.getInputStream();

            if (inputStream != null) {
                bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

                char[] charBuffer = new char[128];
                int bytesRead = -1;

                while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
                    stringBuilder.append(charBuffer, 0, bytesRead);
                }
            } else {
                stringBuilder.append("");
            }
        } catch (IOException ex) {
            log.error("Error reading the request body...");
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException ex) {
                    log.error("Error closing bufferedReader...");
                }
            }
        }

        body = stringBuilder.toString();
    }

    @Override
    public ServletInputStream getInputStream () {
        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body.getBytes());

        ServletInputStream inputStream = new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return false;
            }

            @Override
            public boolean isReady() {
                return false;
            }

            @Override
            public void setReadListener(ReadListener readListener) {

            }

            public int read () throws IOException {
                return byteArrayInputStream.read();
            }
        };

        return inputStream;
    }

    @Override
    public BufferedReader getReader(){
        return new BufferedReader(new InputStreamReader(this.getInputStream()));
    }

    public void resetInputStream(String body) {
        this.body = body == null ? "" : body;
    }

}

//    private String body;
//
////	private String ipConnect;
//
//    public RequestWrapper(HttpServletRequest request) throws IOException {
//        super(request);
//        // get IP
//
//
//        StringBuilder stringBuilder = new StringBuilder();
//        BufferedReader bufferedReader = null;
//        try {
//            // read the payload into the StringBuilder
//            InputStream inputStream = request.getInputStream();
//            if (inputStream != null) {
//                bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
//                char[] charBuffer = new char[1024];
//                int bytesRead = -1;
//                while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
//                    stringBuilder.append(charBuffer, 0, bytesRead);
//                }
//            } else {
//                // make an empty string since there is no payload
//                stringBuilder.append("");
//            }
//        } finally {
//            if (bufferedReader != null) {
//                try {
//                    bufferedReader.close();
//                } catch (IOException iox) {
//                    // ignore
//                }
//            }
//        }
//        body = stringBuilder.toString();
//
//
//
////        BufferedReader bufferedReader = request.getReader();
////        String line;
////        while ((line = bufferedReader.readLine()) != null) {
////            body += line;
////        }
//    }
//
//    public void resetInputStream(String body) {
//        this.body = body == null ? "" : body;
//    }
//
//    public String getBody() {
//        return body;
//    }
//
//    @Override
//    public ServletInputStream getInputStream() throws IOException {
//        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body.getBytes());
//        return new ServletInputStream() {
//            @Override
//            public int read() throws IOException {
//                return byteArrayInputStream.read();
//            }
//
//            @Override
//            public boolean isFinished() {
//                // TODO Auto-generated method stub
//                return false;
//            }
//
//            @Override
//            public boolean isReady() {
//                // TODO Auto-generated method stub
//                return false;
//            }
//
//            @Override
//            public void setReadListener(ReadListener listener) {
//                // TODO Auto-generated method stub
//
//            }
//        };
//    }
//
//    @Override
//    public BufferedReader getReader() throws IOException {
//        return new BufferedReader(new InputStreamReader(this.getInputStream()));
//    }
//
//	/*private String getIP(HttpServletRequest request) {
//		String ipAddress = request.getHeader("X-FORWARDED-FOR");
//		if (ipAddress == null) {
//			ipAddress = request.getRemoteAddr();
//		}
//		return ipAddress;
//	}*/
//}
