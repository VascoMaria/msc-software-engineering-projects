package vvs_htmlUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import com.gargoylesoftware.htmlunit.BrowserVersion;
import com.gargoylesoftware.htmlunit.HttpMethod;
import com.gargoylesoftware.htmlunit.NicelyResynchronizingAjaxController;
import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.WebRequest;
import com.gargoylesoftware.htmlunit.html.HtmlAnchor;
import com.gargoylesoftware.htmlunit.html.HtmlForm;
import com.gargoylesoftware.htmlunit.html.HtmlInput;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import com.gargoylesoftware.htmlunit.html.HtmlTable;
import com.gargoylesoftware.htmlunit.html.HtmlTableRow;
import com.gargoylesoftware.htmlunit.util.NameValuePair;

/*
 * Classe que vai realizar os testes para os pontos c e d do exercicio 2 em HtmlUnit
 * (c) a new sale will be listed as an open sale for the respective customer;
 * (d) after closing a sale, it will be listed as closed;
 */

public class newSale {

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
	
	
	/*
	 * 2 c)
	 * a new sale will be listed as an open sale for the respective customer;
	 * Este teste vai criar uma sale e verificar que a sale esta esta com o estado open
	 */
	 @Test
	 public void createSaleAndTestIsOpen() throws IOException {
		 String vat = "197672337"; 
		 String id = createSale(vat);
		 testSaleOpen(id);
	 }
	
	
	
	/*
	 * 2 d)
	 * after closing a sale, it will be listed as closed;
	 * 
	 * Este teste vai criar uma sale que depois vai fecha-la e verificar que esta fechada com estado closed
	 */
	 @Test
	 public void closeSaleTest() throws IOException {
		 String vat = "197672337"; 
		 String id = createSale(vat);
		 closeSaleAndTest(id);	
	 }
	
	 
	/*
	 * Metodo privado que verifica que uma sale aberta esta com o estado O ou seja esta listada como open
	 */
	private void testSaleOpen(String saleID) throws IOException{
		
		HtmlPage reportPage;
		WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + "UpdateSaleStatusPageControler"),
	                HttpMethod.GET);
		reportPage = webClient.getPage(request);
		assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
		
		 // Seleciona a tabela usando XPath
	    final HtmlTable table = reportPage.getFirstByXPath("//table[@class='w3-table w3-bordered']");
	    assertNotNull("Table not found", table);

	    boolean saleFound = false;
	    for (final HtmlTableRow row : table.getRows()) {
	        // Pula a linha de cabeçalho
	        if (row.equals(table.getRow(0))) continue;

	        // Verifica se a linha tem pelo menos 4 células
	        if (row.getCells().size() < 4) continue;

	        final String id = row.getCell(0).asText();
	        final String status = row.getCell(3).asText();
	        if (id.equals(saleID)) {
	            saleFound = true;
	            // Verifica se o status é "O"
	            assertEquals("O", status);
	            break;
	        }
	    }

	    // Garante que a venda foi encontrada na tabela
	    assertTrue("Sale ID not found in the table", saleFound);
		
		
	}
	
	/*
	 * Metodo privado que vai fechar uma sale e verificar o estado se esta C  ou seja esta listada como closed
	 */
	private void closeSaleAndTest(String saleID) throws IOException {
		HtmlPage reportPage;
		WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + "UpdateSaleStatusPageControler"),
	                HttpMethod.GET);
		request.setRequestParameters(new ArrayList<NameValuePair>());
		request.getRequestParameters().add(new NameValuePair("id", saleID));
		reportPage = webClient.getPage(request);
		assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
		
		 // Seleciona a tabela usando XPath
	    final HtmlTable table = reportPage.getFirstByXPath("//table[@class='w3-table w3-bordered']");
	    assertNotNull("Table not found", table);

	    boolean saleFound = false;
	    for (final HtmlTableRow row : table.getRows()) {
	        // Pula a linha de cabeçalho
	        if (row.equals(table.getRow(0))) continue;

	        // Verifica se a linha tem pelo menos 4 células
	        if (row.getCells().size() < 4) continue;

	        final String id = row.getCell(0).asText();
	        final String status = row.getCell(3).asText();
	        if (id.equals(saleID)) {
	            saleFound = true;
	            // Verifica se o status é "C"
	            assertEquals("C", status);
	            break;
	        }
	    }

	    // Garante que a venda foi encontrada na tabela
	    assertTrue("Sale ID not found in the table", saleFound);

	    
		
	}
	
	
	/*
	 * Metodo privado que vai criar uma sale para aquele vat
	 */
	private String createSale(String VAT) throws IOException {

        // get a specific link
        HtmlAnchor addSaleLink = page.getAnchorByHref("addSale.html");
        // click on it
        HtmlPage nextPage = (HtmlPage) addSaleLink.openLinkInNewWindow();
        // check if title is the one expected
        assertEquals("New Sale", nextPage.getTitleText());

        // get the page first form:
        HtmlForm addSaleForm = nextPage.getForms().get(0);

        // place data at form
        HtmlInput vatInput = addSaleForm.getInputByName("customerVat");
        vatInput.setValueAttribute(VAT);

        // submit form
        HtmlInput submit = addSaleForm.getInputByValue("Add Sale");

        // check if report page includes the proper values
        HtmlPage reportPage = submit.click();
        String textReportPage = reportPage.asText();
        assertTrue(textReportPage.contains(VAT));

        // Build a GET request
        WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + "GetSalePageController"),
                HttpMethod.GET);

        // Set the request parameters
        request.setRequestParameters(new ArrayList<NameValuePair>());
        request.getRequestParameters().add(new NameValuePair("customerVat", VAT));
        request.getRequestParameters().add(new NameValuePair("submit", "Get+Sales"));

        try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
            reportPage = (HtmlPage) webClient.getPage(request);
            assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
        }

        HtmlTableRow aux = null;

        final HtmlTable table = reportPage.getFirstByXPath("//table[contains(@class, 'w3-table w3-bordered')]");
               
        
        for (final HtmlTableRow row : table.getRows()) {
        	aux = row;
        	System.out.println("row - "+row);
            
        }
        
        return aux.getCell(0).asText();
    }
	
	
	
}
