package vvs_htmlUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import com.gargoylesoftware.htmlunit.BrowserVersion;
import com.gargoylesoftware.htmlunit.HttpMethod;
import com.gargoylesoftware.htmlunit.NicelyResynchronizingAjaxController;
import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.WebRequest;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import com.gargoylesoftware.htmlunit.util.NameValuePair;

public class AddAddressParametersTest {

	
	private static final String APPLICATION_URL = "http://localhost:8080/VVS_webappdemo/";
	private static WebClient webClient;
	private static HtmlPage page;
	

	
	@BeforeClass
	public static void setUpClass() throws Exception {
		webClient = new WebClient(BrowserVersion.getDefault());
		
		// possible configurations needed to prevent JUnit tests to fail for complex HTML pages
        webClient.setJavaScriptTimeout(15000);
        webClient.getOptions().setJavaScriptEnabled(true);
        webClient.getOptions().setThrowExceptionOnScriptError(false);
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setCssEnabled(false);
        webClient.setAjaxController(new NicelyResynchronizingAjaxController());
        
		page = webClient.getPage(APPLICATION_URL);
		assertEquals(200, page.getWebResponse().getStatusCode()); // OK status
	}
	
	@AfterClass
	public static void takeDownClass() {
		webClient.close();
	}
	

	
	private static final String CUSTOMER_PAGE = "GetCustomerPageController";
	
	
	
	/*
	 * Este teste verifica a validação dos parâmetros ao adicionar um endereço.
	 *
	 * Certifica-se de que os parâmetros não podem ser vazios e que o código postal deve ser inserido em um formato correto,
	 * como, por exemplo, o formato padrão de códigos postais em Portugal.
	 *
	 * O objetivo é garantir que o sistema não aceite parametros incorretos ao adicionar um novo address.
	 */
	@Test
	public void insertWrongAddressTest() throws IOException {
		final String VAT = "197672337";
		final String ADDRESS = "Rua do Pombal";
		final String DOOR = "10";
		final String POSTAL_CODE = "gg";
		final String LOCALITY = "Santarem";

		int numeroAddress = getAddressCount(VAT);
		
		//Verifica que com o codigo postal mal introduzido nao adiciona
		addAddressPost(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		validarEnderecoNaoAdicionado(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		
		//Verifica que com um dos parametros vazios nao adiciona
		addAddressPost(VAT,ADDRESS,"",POSTAL_CODE,LOCALITY);
		validarEnderecoNaoAdicionado(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		
		//Verifica que com um dos parametros vazios e o o codigo postal mal introduzido nao adiciona
		addAddressPost(VAT,"",DOOR,POSTAL_CODE,LOCALITY);
		validarEnderecoNaoAdicionado(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		

		assertEquals(numeroAddress, getAddressCount(VAT));
	}
	
	
	
	/**
	 * 
	 * Verifica se a tabela de endereços não contém o endereço que foi tentado inserir incorretamente.
	 * 
 	 * Esta função valida que os parâmetros fornecidos não foram adicionados à tabela que contem os address.
 	 * 
	 * 
	 * @throws IOException
	 */
	private void validarEnderecoNaoAdicionado(String vat, String address, String door, String postal_code, String locality) throws IOException {
		HtmlPage reportPage;

		try (WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			java.net.URL url = new java.net.URL(APPLICATION_URL + CUSTOMER_PAGE);
			WebRequest requestSettings = new WebRequest(url, HttpMethod.GET);

			// Set the request parameters
			requestSettings.setRequestParameters(new ArrayList<NameValuePair>());
			requestSettings.getRequestParameters().add(new NameValuePair("vat", vat));
			requestSettings.getRequestParameters().add(new NameValuePair("submit", "Get+Customer"));

			reportPage = webClient.getPage(requestSettings);
			assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
			
			// Verifica se o endereço não está presente na página do relatorio
			String expected = address + '\t' + door + '\t' + postal_code + '\t' + locality;
			assertFalse(reportPage.asText().contains(expected));
			
		} catch (RuntimeException e) {
			e.printStackTrace();
		} 

	}
	
	
	
	/*
	 * Adiciona um endereço usando uma requisição POST
	 */
	
	private void addAddressPost(String vat, String address, String door, String postal_code, String locality) throws IOException {
		HtmlPage reportPage;

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			
			WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + CUSTOMER_PAGE),HttpMethod.POST);
			String formData = String.format("vat=%s&address=%s&door=%s&postalCode=%s&locality=%s", vat, address, door, postal_code, locality);
			request.setRequestBody(formData);
			reportPage = (HtmlPage) webClient.getPage(request);
		}

	}
	
	
	/**
	 * Ve o numero de address que o cliente VAT tem
	 * 
	 * @return numero de addrress que o client Vat tem
	 * @throws IOException
	 */
	private int getAddressCount(String vat) throws IOException {
		HtmlPage reportPage;

		try (// Build a GET request
		WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			java.net.URL url = new java.net.URL(APPLICATION_URL + CUSTOMER_PAGE);
			WebRequest requestS = new WebRequest(url, HttpMethod.GET);

			// Set the request parameters
			requestS.setRequestParameters(new ArrayList<NameValuePair>());
			requestS.getRequestParameters().add(new NameValuePair("vat", vat));
			requestS.getRequestParameters().add(new NameValuePair("submit", "Get+Customer"));

			reportPage = webClient.getPage(requestS);
			assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
			if (!reportPage.asXml().contains("table")) {
				return 0;
			} else {
				Pattern pattern = Pattern.compile("<tr class=\"w3-black\">");
				Matcher matcher = pattern.matcher(reportPage.asXml());
				int count = -1;
				while (matcher.find())
					count++;
				return count;
			}
		} catch (RuntimeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return 0;
		}
	}
		
}
