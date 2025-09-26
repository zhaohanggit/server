//package com.winter.utils;
//
//import com.alibaba.fastjson.JSON;
//import java.io.BufferedReader;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.io.OutputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.HashMap;
//import java.util.Map;
//
//public class HttpClient {
//
//    public static void main(String[] args) {
//        HttpURLConnection con = null;
//
//        BufferedReader buffer = null;
//        StringBuffer resultBuffer = null;
//
//        try {
//            URL url = new URL("http://10.30.10.151:8012/gateway.do");
//            //得到连接对象
//            con = (HttpURLConnection) url.openConnection();
//            //设置请求类型
//            con.setRequestMethod("POST");
//            //设置Content-Type，此处根据实际情况确定
//            con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
//            //允许写出
//            con.setDoOutput(true);
//            //允许读入
//            con.setDoInput(true);
//            //不使用缓存
//            con.setUseCaches(false);
//            OutputStream os = con.getOutputStream();
//            Map paraMap = new HashMap();
//            paraMap.put("type", "wx");
//            paraMap.put("mchid", "10101");
//            //组装入参
//            os.write(("consumerAppId=test&serviceName=queryMerchantService&params=" + JSON.toJSONString(paraMap)).getBytes());
//            //得到响应码
//            int responseCode = con.getResponseCode();
//            if (responseCode == HttpURLConnection.HTTP_OK) {
//                //得到响应流
//                InputStream inputStream = con.getInputStream();
//                //将响应流转换成字符串
//                resultBuffer = new StringBuffer();
//                String line;
//                buffer = new BufferedReader(new InputStreamReader(inputStream, "GBK"));
//                while ((line = buffer.readLine()) != null) {
//                    resultBuffer.append(line);
//                }
//                System.out.println("result:" + resultBuffer.toString());
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}
