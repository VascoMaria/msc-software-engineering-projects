package vvs_htmlUnit;

import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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




public class newSaleDelivery {

	private static final String APPLICATION_URL = "http://localhost:8080/VVS_webappdemo/";
	private static WebClient webClient;
	private static HtmlPage page;
	private static final String ADD_CUSTOMER = "AddCustomerPageController";

	@BeforeClass
	public static void setUpClass() throws Exception {
		webClient = new WebClient(BrowserVersion.getDefault());

		// possible configurations needed to prevent JUnit tests to fail for complex
		// HTML pages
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
	 * Teste que cria um novo cliente, cria uma nova sale para ele, insere uma entrega para essa venda e depois exibe a entrega da venda.
	 * O teste verifica se todas as páginas contêm as informações esperadas
	 */
	@Test
	public void insertSaleDeliveryTest() throws IOException {

		final String VAT = "503183504";
		final String NAME = "FCUL";
		final String PHONE = "217500000";
		final String ADDRESS = "Rua do Pombal";
		final String DOOR = "10";
		final String POSTAL_CODE = "2005-395";
		final String LOCALITY = "Santarem";

		addCustomer(VAT,NAME,PHONE);

		String saleId = createSale(VAT);

		addAddress(VAT, ADDRESS, DOOR, POSTAL_CODE, LOCALITY);

		// get a add Delivery Link
		HtmlAnchor addDeliveryLink = page.getAnchorByHref("saleDeliveryVat.html");
		// click on it
		HtmlPage nextPage = (HtmlPage) addDeliveryLink.openLinkInNewWindow();
		// check if title is the one expected
		assertEquals("Enter Name", nextPage.getTitleText());

		// get the page first form:
		HtmlForm addDeliveryToSaleForm = nextPage.getForms().get(0);

		// place data at form
		HtmlInput vatInput = addDeliveryToSaleForm.getInputByName("vat");
		vatInput.setValueAttribute(VAT);

		// submit form
		HtmlInput submit = addDeliveryToSaleForm.getInputByValue("Get Customer");

		// check if report page includes the proper values
		HtmlPage reportPage = submit.click();
		String textReportPage = reportPage.asText();
		assertTrue(textReportPage.contains(VAT));

		// Build a GET request
		WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + "AddSaleDeliveryPageController"),
				HttpMethod.GET);

		// Set the request parameters
		request.setRequestParameters(new ArrayList<NameValuePair>());
		request.getRequestParameters().add(new NameValuePair("vat", VAT));
		request.getRequestParameters().add(new NameValuePair("submit", "Get+Sales"));

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			reportPage = webClient.getPage(request);
			assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
		}

		String lastAddrId = "";
		final HtmlTable table = (HtmlTable) reportPage.querySelector(".w3-table.w3-bordered");

		// Check if the table exists
		if (table != null) {
			// Get the rows of the table
			final List<HtmlTableRow> rows = table.getRows();

			// Get the last row (excluding the header row)
			if (rows.size() > 1) {
				HtmlTableRow lastRow = rows.get(rows.size() - 1);
				lastAddrId = lastRow.getCell(0).asText();
				System.out.println("Last Address ID: " + lastAddrId);
			} else {
				System.out.println("No data rows found in the table.");
			}
		} else {
			System.out.println("Table not found.");
		}

		System.out.println(lastAddrId);
		// get the page first form:
		addDeliveryToSaleForm = reportPage.getForms().get(0);

		// place data at form
		HtmlInput addrInput = addDeliveryToSaleForm.getInputByName("addr_id");
		addrInput.setValueAttribute(lastAddrId);
		HtmlInput saleInput = addDeliveryToSaleForm.getInputByName("sale_id");
		saleInput.setValueAttribute(saleId);

		// submit form
		submit = addDeliveryToSaleForm.getInputByValue("Insert");

		// check if report page includes the proper values
		// POST
		reportPage = submit.click();
		textReportPage = reportPage.asText();
		assertTrue(textReportPage.contains(VAT));

		
		
		// Build a GET request
		request = new WebRequest(new java.net.URL(APPLICATION_URL + "GetSaleDeliveryPageController"), HttpMethod.GET);

		// Set the request parameters
		request.setRequestParameters(new ArrayList<NameValuePair>());
		request.getRequestParameters().add(new NameValuePair("vat", VAT));
		request.getRequestParameters().add(new NameValuePair("submit", "Get+Sales"));

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			reportPage = webClient.getPage(request);
			assertEquals(HttpMethod.GET, reportPage.getWebResponse().getWebRequest().getHttpMethod());
		}

		final HtmlTable table2 = (HtmlTable) reportPage.querySelector(".w3-table.w3-bordered");
		HtmlTableRow lastRow = null;
		if (table2 != null) {
			// Get the rows of the table
			final List<HtmlTableRow> rows = table2.getRows();

			// Initialize a variable to store the last row

			// Get the last row (excluding the header row)
			if (rows.size() > 1) {
				lastRow = rows.get(rows.size() - 1);

			} else {
				System.out.println("No data rows found in the table.");
			}
		} else {
			System.out.println("Table not found.");
		}
		
		//Verifica se esta a exibir a delivery da sale
		assertTrue(lastRow.getCell(1).asText().equals(saleId));
		assertTrue(lastRow.getCell(2).asText().equals(lastAddrId));

	}
	
	
	
	/*
	 * Adiciona um address a um cliente e verifica se foi adicionado
	 */
	private void addAddress(String vat, String address, String door, String postal_code, String locality)
			throws IOException {
		// get a specific link
		HtmlAnchor addAddressLink = page.getAnchorByHref("addAddressToCustomer.html");
		// click on it
		HtmlPage nextPage = (HtmlPage) addAddressLink.openLinkInNewWindow();
		// check if title is the one expected
		assertEquals("Enter Address", nextPage.getTitleText());

		// get the page first form:
		HtmlForm addAddressForm = nextPage.getForms().get(0);
		// place data at form
		HtmlInput vatInput = addAddressForm.getInputByName("vat");
		vatInput.setValueAttribute(vat);
		HtmlInput addressInput = addAddressForm.getInputByName("address");
		addressInput.setValueAttribute(address);
		HtmlInput doorInput = addAddressForm.getInputByName("door");
		doorInput.setValueAttribute(door);
		HtmlInput postalCodeInput = addAddressForm.getInputByName("postalCode");
		postalCodeInput.setValueAttribute(postal_code);
		HtmlInput localityInput = addAddressForm.getInputByName("locality");
		localityInput.setValueAttribute(locality);
		// submit form
		HtmlInput submit = addAddressForm.getInputByValue("Insert");

		// check if report page includes the proper values
		HtmlPage reportPage = submit.click();
		String textReportPage = reportPage.asText();
		System.out.println(textReportPage);
		assertTrue(textReportPage.contains(address));
		assertTrue(textReportPage.contains(door));
		assertTrue(textReportPage.contains(postal_code));
		assertTrue(textReportPage.contains(locality));

	}

	/*
	 * Adiciona um cliente e verifica se foi adicionado
	 */
	private void addCustomer(String vat, String designation, String phone) throws IOException {
		// get a specific link
		// get a specific link
		HtmlAnchor addCustomerLink = page.getAnchorByHref("addCustomer.html");
		// click on it
		HtmlPage nextPage = (HtmlPage) addCustomerLink.openLinkInNewWindow();
		// check if title is the one expected
		assertEquals("Enter Name", nextPage.getTitleText());

		// get the page first form:
		HtmlForm addCustomerForm = nextPage.getForms().get(0);

		// place data at form
		HtmlInput vatInput = addCustomerForm.getInputByName("vat");
		vatInput.setValueAttribute(vat);
		HtmlInput designationInput = addCustomerForm.getInputByName("designation");
		designationInput.setValueAttribute(designation);
		HtmlInput phoneInput = addCustomerForm.getInputByName("phone");
		phoneInput.setValueAttribute(phone);
		// submit form
		HtmlInput submit = addCustomerForm.getInputByName("submit");

		// check if report page includes the proper values
		HtmlPage reportPage = submit.click();
		
		String textReportPage = reportPage.asText();
//		System.out.println(textReportPage);  // check if it is the report page
		assertEquals("Customer Info", reportPage.getTitleText());
		assertTrue(textReportPage.contains(designation));
		assertTrue(textReportPage.contains(phone));

	}

	
	//alternative, POST request para inserir um customer
	@SuppressWarnings({ "unused" })
	private void insertClient(String name, String phone, String vat) throws IOException {
		HtmlPage reportPage;

		try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
			WebRequest req = new WebRequest(new java.net.URL(APPLICATION_URL + ADD_CUSTOMER), HttpMethod.POST);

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

	/*
	 * Cria uma sale e verifica se foi criada e retorna o id da sale criada 
	 * @return id da nova sale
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
			System.out.println("row - " + row);

		}

		return aux.getCell(0).asText();
	}
	
	
	
//	private void addAddress(String vat, String address, String door, String postal_code, String locality) throws IOException {
//	HtmlPage reportPage;
//
//	try (final WebClient webClient = new WebClient(BrowserVersion.getDefault())) {
//		
//		WebRequest request = new WebRequest(new java.net.URL(APPLICATION_URL + CUSTOMER_PAGE),HttpMethod.POST);
//		String formData = String.format("vat=%s&address=%s&door=%s&postalCode=%s&locality=%s", vat, address, door, postal_code, locality);
//		request.setRequestBody(formData);
//		reportPage = (HtmlPage) webClient.getPage(request);
//	}
//
//	// Verifica se esta na pagina correta
//	assertTrue(reportPage.getTitleText().equals("Customer Info"));
//
//	String textReportPage = reportPage.asText();
//
//	// Verifica se adicionou o address introduzido
//	String expected_address = address + '\t' + door + '\t' + postal_code + '\t' + locality;
//	assertTrue(textReportPage.contains(expected_address));
//
//}
}
