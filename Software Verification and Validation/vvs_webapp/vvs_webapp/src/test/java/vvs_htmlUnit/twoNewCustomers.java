package vvs_htmlUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import com.gargoylesoftware.htmlunit.BrowserVersion;
import com.gargoylesoftware.htmlunit.HttpMethod;
import com.gargoylesoftware.htmlunit.NicelyResynchronizingAjaxController;
import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.WebRequest;
import com.gargoylesoftware.htmlunit.html.HtmlAnchor;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import com.gargoylesoftware.htmlunit.html.HtmlTable;
import com.gargoylesoftware.htmlunit.html.HtmlTableRow;


public class twoNewCustomers {
	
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
	
	
	private static final String ALL_CUSTOMERS = "GetAllCustomersPageController";
	private static final String TABLE_ALL_CUSTOMERS = "clients";


	private static final String ADD_CUSTOMER = "AddCustomerPageController";
	
	
	/*
	 * Teste 2b
	 * insert two new customers and check if all the information is properly
		listed in the List All Customers use case;
	 */
	@Test
	public void testeAllCustomersInsert() throws IOException {
		final String name  = "Vodafone";
		final String name2  = "TAP";
		final String phone  = "961234567";
		final String phone2  = "931234567";
		final String vat = "502544180";
		final String vat2 = "500278725";
		
		
		insertClientPost(name, phone, vat);
		insertClientPost(name2, phone2, vat2);
		
		HtmlTable table = getTable();
		int linhaQueQuero = table.getRowCount();
		System.out.println("linha que quero "+ linhaQueQuero);
		HtmlTableRow lastRow =table.getRow(linhaQueQuero-1);
		System.out.println(lastRow);
		HtmlTableRow penultimaRow =table.getRow(linhaQueQuero-2);
		
		
		final String nameAllCustomers = penultimaRow.getCell(0).asText();
		final String nameAllCustomers2 = lastRow.getCell(0).asText();
		assertEquals(name,nameAllCustomers);
		assertEquals(name2,nameAllCustomers2);
		
		final String phoneAllCustomers = penultimaRow.getCell(1).asText();
		final String phoneAllCustomers2 = lastRow.getCell(1).asText();
		assertEquals(phone,phoneAllCustomers);
		assertEquals(phone2,phoneAllCustomers2);
		
		final String vatAllCustomers = penultimaRow.getCell(2).asText();
		final String vatAllCustomers2 = lastRow.getCell(2).asText();
		assertEquals(vat,vatAllCustomers);
		assertEquals(vat2,vatAllCustomers2);


	}

	
	private void insertClientPost(String name, String phone, String vat) throws IOException {
		HtmlPage reportPage;

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			WebRequest req = new WebRequest(new java.net.URL(APPLICATION_URL + ADD_CUSTOMER),
					HttpMethod.POST);

			String formData = String.format("vat=%s&designation=%s&phone=%s", vat, name, phone);
			req.setRequestBody(formData);

			reportPage = (HtmlPage) webClient.getPage(req);
		}

		String textReportPage = reportPage.asText();
		
		System.out.println(textReportPage);
		// Verificar se o titulo da pagina esta correto
		assertTrue(textReportPage.contains("Client Info"));

		// Verifica se adicionou o address introduzido
		String expectedName = "Name: " + name;
	    String expectedPhone = "Contact Info: " + phone;

	    assertTrue(textReportPage.contains(expectedName));
	    assertTrue(textReportPage.contains(expectedPhone));

	}
	
	
	
	
	private HtmlTable getTable() throws IOException {
		HtmlAnchor getCustomersLink = page.getAnchorByHref(ALL_CUSTOMERS);
		HtmlPage nextPage = (HtmlPage) getCustomersLink.openLinkInNewWindow();

		return nextPage.getHtmlElementById(TABLE_ALL_CUSTOMERS);

	}
	


	
}
