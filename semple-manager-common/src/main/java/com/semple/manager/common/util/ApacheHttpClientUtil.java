package com.semple.manager.common.util;

import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLContext;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @className：HttpAPIServiceImpl
 * @description：
 * @author：wh02076_Roy
 * @createDate：2019-10-29 19:07
 */
@Component
@Slf4j
public class ApacheHttpClientUtil {

	private static int statusCode = 200;

	@Autowired
	private CloseableHttpClient httpClient;

	@Autowired
	private RequestConfig config;

	public String doGet(String url,Map<String, String> headers) throws IOException {
		log.info(" http get 请求 url:{},headers:{}",url,JsonUtils.toJson(headers));
		/** 声明 http get 请求 */
		HttpGet httpGet = new HttpGet(url);
		/** 装载配置信息 */
		httpGet.setConfig(config);

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpGet.setHeader(key, headers.get(key));
			}
		}
		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpGet);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				String result = EntityUtils.toString(response.getEntity(), "UTF-8");
				log.info("请求成功，url：{}，请求结果：{}",url,result);
				return result;
			}else{
				log.error("请求失败，url：{}，请求结果状态码：{}",url,response.getStatusLine().getStatusCode());
				return  null;
			}
		} catch (Exception e) {
			log.error("发送http的get请求异常，url为{},异常信息为{}", url, ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	public String doGet(String url, Map<String, String> map,Map<String, String> headers) throws IOException, URISyntaxException {
		URIBuilder uriBuilder = new URIBuilder(url);
		if (map != null) {
			/** 遍历map,拼接请求参数 */
			for (Map.Entry<String, String> entry : map.entrySet()) {
				uriBuilder.setParameter(entry.getKey(), entry.getValue());
			}
		}
		/** 调用不带参数的get请求 */
		return this.doGet(uriBuilder.build().toString(),headers);
	}


	public String doPost(String url, Map<String, Object> map,Map<String, String> headers) throws IOException {
		log.info(" http post 请求 url:{},参数：{},headers:{}",url,JsonUtils.toJson(map),JsonUtils.toJson(headers));
		/** 声明httpPost请求 */
		HttpPost httpPost = new HttpPost(url);
		/** 加入配置信息 */
		httpPost.setConfig(config);
		/** 判断map是否为空，不为空则进行遍历，封装from表单对象 */
		if (map != null) {
			List<NameValuePair> list = new ArrayList<NameValuePair>();
			for (Map.Entry<String, Object> entry : map.entrySet()) {
				list.add(new BasicNameValuePair(entry.getKey(), ObjectUtils.isNullOrEmpty(entry.getValue())? null :
						entry.getValue().toString()));
			}
			/** 构造from表单对象 */
			UrlEncodedFormEntity urlEncodedFormEntity = new UrlEncodedFormEntity(list, "UTF-8");
			/** 把表单放到post里 */
			httpPost.setEntity(urlEncodedFormEntity);
		}

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpPost.setHeader(key, headers.get(key));
			}
		}

		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpPost);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				String reuslt = EntityUtils.toString(response.getEntity(), "UTF-8");
				log.info("请求成功，url：{}，请求结果：{}",url,reuslt);
				return reuslt;
			}
			log.error("访问失败的http的code是:{}",response.getStatusLine().getStatusCode());
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(map);
			log.error("发送http的post请求异常，url为{},参数为:{},异常信息为{}", url, parameterStr,
					ExceptionUtils.getThrowables(e));

		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}


	public String doPatch(String url, String  jsonStr,Map<String, String> headers) throws IOException {
		log.info(" http post 请求 url:{},参数：{},headers:{}",url,jsonStr,JsonUtils.toJson(headers));
		/** 声明httpPost请求 */
		HttpPatch httpPost = new HttpPatch(url);
		/** 加入配置信息 */
		httpPost.setConfig(config);
		httpPost.addHeader("Content-Type", "application/json");
		/** 防止中文乱码 */
		httpPost.setEntity(new StringEntity(jsonStr, "UTF-8"));

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpPost.setHeader(key, headers.get(key));
			}
		}

		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpPost);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				String result = EntityUtils.toString(response.getEntity(), "UTF-8");
				log.info("请求成功，url：{}，请求结果：{}",url,result);
				return result;
			}
			log.error("访问失败的http的code是:{}",response.getStatusLine().getStatusCode());
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(jsonStr);
			log.error("发送http的postJson请求异常，url为{},参数为:{},异常信息为{}", url, parameterStr, ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	public String doPostV2(String url, Map<String, String> map,Map<String, String> headers) throws IOException {
		log.info(" http post 请求 url:{},参数：{},headers:{}",url,JsonUtils.toJson(map),JsonUtils.toJson(headers));
		/** 声明httpPost请求 */
		HttpPost httpPost = new HttpPost(url);
		/** 加入配置信息 */
		httpPost.setConfig(config);
		/** 判断map是否为空，不为空则进行遍历，封装from表单对象 */
		if (map != null) {
			List<NameValuePair> list = new ArrayList<NameValuePair>();
			for (Map.Entry<String, String> entry : map.entrySet()) {
				list.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
			}
			/** 构造from表单对象 */
			UrlEncodedFormEntity urlEncodedFormEntity = new UrlEncodedFormEntity(list, "UTF-8");
			/** 把表单放到post里 */
			httpPost.setEntity(urlEncodedFormEntity);
		}

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpPost.setHeader(key, headers.get(key));
			}
		}

		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpPost);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				String result = EntityUtils.toString(response.getEntity(), "UTF-8");
				log.info("请求成功，url：{}，请求结果：{}",url,result);
				return result;
			}
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(map);
			log.error("发送http的post请求异常，url为{},参数为:{},异常信息为{}", url, parameterStr,
					ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	public String doPost(String url,Map<String, String> headers) throws IOException {
		return this.doPost(url, null);
	}

	public String doPostJson(String url, String jsonStr,Map<String, String> headers) throws IOException {
		log.info(" http post 请求 url:{},参数：{},headers:{}",url,jsonStr,JsonUtils.toJson(headers));
		/** 声明httpPost请求 */
		HttpPost httpPost = new HttpPost(url);
		/** 加入配置信息 */
		httpPost.setConfig(config);
		httpPost.addHeader("Content-Type", "application/json");
		/** 防止中文乱码 */
		httpPost.setEntity(new StringEntity(jsonStr, "UTF-8"));

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpPost.setHeader(key, headers.get(key));
			}
		}

		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpPost);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				String result = EntityUtils.toString(response.getEntity(), "UTF-8");
				log.info("请求成功，url：{}，请求结果：{}",url,result);
				return result;
			}
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(jsonStr);
			log.error("发送http的postJson请求异常，url为{},参数为:{},异常信息为{}", url, parameterStr, ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	public String doGetSsl(String url, Map<String, Object> params) throws IOException, URISyntaxException {
		URIBuilder uriBuilder = new URIBuilder(url);
		if (params != null) {
			/** 遍历map,拼接请求参数 */
			for (Map.Entry<String, Object> entry : params.entrySet()) {
				uriBuilder.setParameter(entry.getKey(), entry.getValue().toString());
			}
		}
		/** 发起请求 */
		CloseableHttpResponse response = null;
		try (CloseableHttpClient httpClient = createHttpClient()) {
			/** 声明 http get 请求 */
			HttpGet httpGet = new HttpGet(uriBuilder.build().toString());

			/** 装载配置信息 */
			httpGet.setConfig(config);
			response = httpClient.execute(httpGet);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				return EntityUtils.toString(response.getEntity(), "UTF-8");
			}
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(params);
			log.error("发送http的postJson请求异常，url为{},参数为{},异常信息为{}", url, parameterStr, ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	public String wxFaceformUpload(String urlStr, Map<String, String> textMap, Map<String, byte[]> fileMap) {
		HttpURLConnection conn = null;
		String BOUNDARY = "-----------------12345654321-----------";
		try {
			URL url = new URL(urlStr);
			conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(5000);
			conn.setReadTimeout(60000);
			conn.setDoOutput(true);
			conn.setDoInput(true);
			conn.setUseCaches(false);
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Connection", "Keep-Alive");
			conn.setRequestProperty("User-Agent",
					"Mozilla/5.0 (Windows; U; Windows NT 6.1; zh-CN; rv:1.9.2.6)");
			conn.setRequestProperty("Content-Type",
					"multipart/form-data; boundary=" + BOUNDARY);
			conn.setRequestProperty("Charset", "UTF-8");
			OutputStream out = new DataOutputStream(conn.getOutputStream());
			if (textMap != null) {
				StringBuffer strBuf = new StringBuffer();
				Iterator iter = textMap.entrySet().iterator();
				while (iter.hasNext()) {
					Map.Entry entry = (Map.Entry) iter.next();
					String inputName = (String) entry.getKey();
					String inputValue = (String) entry.getValue();
					if (inputValue == null) {
						continue;
					}
					strBuf.append("\r\n").append("--").append(BOUNDARY)
							.append("\r\n");
					strBuf.append("Content-Disposition: form-data; name=\""
							+ inputName + "\"\r\n\r\n");
					strBuf.append(inputValue);
				}
				out.write(strBuf.toString().getBytes("UTF-8"));
			}
			if (fileMap != null) {
				Iterator iter = fileMap.entrySet().iterator();
				while (iter.hasNext()) {
					Map.Entry entry = (Map.Entry) iter.next();
					String inputName = (String) entry.getKey();
					byte []  image = (byte[]) entry.getValue();
					if (image == null) {
						continue;
					}
					StringBuffer strBuf = new StringBuffer();
					strBuf.append("\r\n").append("--").append(BOUNDARY)
							.append("\r\n");
					strBuf.append("Content-Disposition: form-data; name=\""
							+ inputName + "\"; filename=\"" + " "
							+ "\"\r\n");
					strBuf.append("Content-Type:" + "application/octet-stream" + "\r\n\r\n");
					out.write(strBuf.toString().getBytes("UTF-8"));
					out.write(image);
				}
			}
			byte[] endData = ("\r\n--" + BOUNDARY + "--\r\n").getBytes();
			out.write(endData);
			out.flush();
			out.close();
			int responseCode = conn.getResponseCode();

			if (responseCode == statusCode) {
				// 读取返回数据
				StringBuffer strBuf = new StringBuffer();
				BufferedReader reader = new BufferedReader(new InputStreamReader(
						conn.getInputStream(),"UTF-8"));
				String line = null;
				while ((line = reader.readLine()) != null) {
					strBuf.append(line).append("\n");
				}
				String content = strBuf.toString();
				reader.close();
				return content;
			}else{
				// 读取返回数据
				StringBuffer strBuf = new StringBuffer();
				BufferedReader reader = new BufferedReader(new InputStreamReader(
						conn.getErrorStream(),"UTF-8"));
				String line = null;
				while ((line = reader.readLine()) != null) {
					strBuf.append(line).append("\n");
				}
				String content = strBuf.toString();
				reader.close();
				log.info("小程序的人脸识别上传图片失败，url为{},参数为{},返回状态码为{}，返回信息为{}", urlStr, JsonUtils.toJson(textMap), responseCode, JsonUtils.toJson(content));
				return content;
			}
		}catch (Exception e) {
			String parameterStr = JsonUtils.toJson(textMap);
			log.error("小程序的人脸识别上传图片异常，url为{0},参数为{1},异常信息为{2}", urlStr, parameterStr, ExceptionUtils.getThrowables(e));
		}finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
		return null;
	}

	public String doPostJsonTxxst(String url, String jsonStr, String signature, String signatureAlgorithm)
			throws IOException {
		/** 声明httpPost请求 */
		HttpPost httpPost = new HttpPost(url);
		/** 加入配置信息 */
		httpPost.setConfig(config);
		httpPost.addHeader("Accept","application/json");
		httpPost.addHeader("Content-Type", "application/json");
		httpPost.addHeader("X-Signature",signature);
		httpPost.addHeader("X-Signature-Algorithm",signatureAlgorithm);
		/** 防止中文乱码 */
		httpPost.setEntity(new StringEntity(jsonStr, "UTF-8"));

		/** 发起请求 */
		CloseableHttpResponse response = null;
		try {
			response = this.httpClient.execute(httpPost);
			/** 判断状态码是否为200 */
			if (response.getStatusLine().getStatusCode() == statusCode) {
				/** 返回响应体的内容 */
				return EntityUtils.toString(response.getEntity(), "UTF-8");
			}
		} catch (Exception e) {
			String parameterStr = JsonUtils.toJson(jsonStr);
			log.error("发送http的postJson请求异常，url为{},参数为:{},异常信息为{}", url, parameterStr, ExceptionUtils.getThrowables(e));
		} finally {
			if (response != null) {
				response.close();
			}
		}
		return null;
	}

	private CloseableHttpClient createHttpClient()
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {
		SSLContext sslcontext = SSLContexts.custom().loadTrustMaterial(null, (chain, authType) -> true).build();

		SSLConnectionSocketFactory sslSf = new SSLConnectionSocketFactory(sslcontext, null, null,
				new NoopHostnameVerifier());

		return HttpClients.custom().setSSLSocketFactory(sslSf).build();
	}

}
