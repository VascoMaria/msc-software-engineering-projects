package vvs_htmlUnit;

import static org.junit.Assert.assertEquals;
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



public class twoNewAddresses {
	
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
	
	
	/*  Teste 2a
	 * 
	 *  Classe que insere dois novos addresses para um cliente existente, onde vai verificar a tabela de
	 *  endereços desse cliente se incluem esses endereços e se o seu numero total de address foi aumentado em dois;
	 */
	@Test
	public void insertAddressCheckOnTable() throws IOException {
		final String VAT = "197672337";
		final String ADDRESS = "Rua do Pombal";
		final String DOOR = "10";
		final String POSTAL_CODE = "2005-395";
		final String LOCALITY = "Santarem";

		int numeroAddress = getAddressCount(VAT);
		addAddressPost(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		addAddressPost(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		verificarTabela(VAT,ADDRESS,DOOR,POSTAL_CODE,LOCALITY);
		assertEquals(numeroAddress + 2, getAddressCount(VAT));
	}
	
	private void addAddressPost(String vat, String address, String door, String postal_code, String locality) throws IOException {
		HtmlPage reportPage;

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			
			WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + CUSTOMER_PAGE),HttpMethod.POST);
			String formData = String.format("vat=%s&address=%s&door=%s&postalCode=%s&locality=%s", vat, address, door, postal_code, locality);
			request.setRequestBody(formData);
			reportPage = (HtmlPage) webClient.getPage(request);
		}

		// Verifica se esta na pagina correta
		assertTrue(reportPage.getTitleText().equals("Customer Info"));

		String textReportPage = reportPage.asText();

		// Verifica se adicionou o address introduzido
		String expected_address = address + '\t' + door + '\t' + postal_code + '\t' + locality;
		assertTrue(textReportPage.contains(expected_address));

	}
	
	/**
	 * Verifica se a tabela tem o novo address
	 * 
	 * @throws IOException
	 */
	private void verificarTabela(String vat, String address, String door, String postal_code, String locality) throws IOException {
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
			
			
			String expected = address + '\t' + door + '\t' + postal_code + '\t' + locality;
			assertTrue(reportPage.asText().contains(expected));
			
		} catch (RuntimeException e) {
			e.printStackTrace();
		} 

	}
	
	
	/**
	 * ve o numero de address que o cliente VAT tem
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
