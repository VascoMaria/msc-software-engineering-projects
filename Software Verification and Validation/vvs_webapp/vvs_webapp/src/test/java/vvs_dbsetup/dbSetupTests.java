package vvs_dbsetup;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import com.ninja_squad.dbsetup.DbSetup;
import com.ninja_squad.dbsetup.DbSetupTracker;
import com.ninja_squad.dbsetup.Operations;
import com.ninja_squad.dbsetup.destination.Destination;
import com.ninja_squad.dbsetup.destination.DriverManagerDestination;
import com.ninja_squad.dbsetup.operation.Operation;

import static vvs_dbsetup.DBSetupUtils.*;
import webapp.services.*;

public class dbSetupTests {

	private static Destination dataSource;
	
    // the tracker is static because JUnit uses a separate Test instance for every test method.
    private static DbSetupTracker dbSetupTracker = new DbSetupTracker();
	
    @BeforeAll
    public static void setupClass() {
//    	System.out.println("setup Class()... ");
    	
    	startApplicationDatabaseForTesting();
		dataSource = DriverManagerDestination.with(DB_URL, DB_USERNAME, DB_PASSWORD);
    }
    
	@BeforeEach
	public void setup() throws SQLException {
//		System.out.print("setup()... ");
		
		Operation initDBOperations = Operations.sequenceOf(
			  DELETE_ALL
			, INSERT_CUSTOMER_ADDRESS_DATA
			);
		
		DbSetup dbSetup = new DbSetup(dataSource, initDBOperations);
		
        // Use the tracker to launch the DBSetup. This will speed-up tests 
		// that do not change the DB. Otherwise, just use dbSetup.launch();
        dbSetupTracker.launchIfNecessary(dbSetup);
//		dbSetup.launch();
	}
	


	// metoto privado que criei para verificar se exite o cliente
	private boolean hasClient(int vat) throws ApplicationException {	
		CustomersDTO customersDTO = CustomerService.INSTANCE.getAllCustomers();
		
		for(CustomerDTO customer : customersDTO.customers)
			if (customer.vat == vat)
				return true;			
		return false;
	}

	
	/*
	 * a)
	 * 
	 * the SUT does not allow to add a new client with an existing VAT;
	 */
	@Test
	public void existClientTest() throws ApplicationException {
		int vatLuisSantos = 168027852;
		
		//Valida que já existe o cliente 
		assertTrue(hasClient(vatLuisSantos));
		
		//Verifica que é lançado erro ao tentar adicionar um client com um VAT que ja existe
		assertThrows(ApplicationException.class, () -> {
			CustomerService.INSTANCE.addCustomer(168027852, "FCUL", 217500000);
		});
		
	}
	
	
	
	/*
	 * b)
	 *
	 * after the update of a costumer contact, that information should be properly
	 * saved;
	 */
	@Test
	public void updateCustomerContactoTest() throws ApplicationException {
		int vatLuisSantos = 168027852;
		int newNumber = 913800586;

		//Actualiza o contacto do customer
		CustomerService.INSTANCE.updateCustomerPhone(vatLuisSantos, newNumber);

		//Recupera o customer e valida que o contacto foi actualizado
		assertEquals(newNumber, CustomerService.INSTANCE.getCustomerByVat(vatLuisSantos).phoneNumber);
	}
	
	
	
	/*
	 * c) 
	 *   after deleting all costumers, the list of all customers should be empty;
	 */
	@Test
	public void deleteAllCustomersTest() throws ApplicationException {

		//Recupera a listagem de todos os utilizadores 
		List<Integer> customers = CustomerService.INSTANCE.getAllCustomers().customers.stream()
				.map(customer -> customer.vat)
				.collect(Collectors.toList());

		//apaga todos os utilizadores
		for (Integer vat : customers)
			CustomerService.INSTANCE.removeCustomer(vat);

		
		//Verifica que nao existe nenhum customer
		assertEquals(CustomerService.INSTANCE.getAllCustomers().customers.size(),0);
	}
	
	
	/*
	 * d) 
	 *  after deleting a certain costumer, it’s possible to add it back without
	 *	lifting exceptions;
	 */
	@Test
	public void deleteAndAddCustomerTest() throws ApplicationException {
		int vat = 168027852;
		String nome = "LUIS SANTOS";
		int telefone = 964294317;

		//Remove o customer com este VAT
		CustomerService.INSTANCE.removeCustomer(vat);

		//valida que o customer com aquele vat foi mesmo apagado
		assertThrows(ApplicationException.class, () -> {
			CustomerService.INSTANCE.getCustomerByVat(vat);
			});
		
		//adiciona o mesmo customer
		CustomerService.INSTANCE.addCustomer(vat, nome, telefone);

		//valida que todos os dados foram bem inseridos 
		assertEquals(nome, CustomerService.INSTANCE.getCustomerByVat(vat).designation);
		assertEquals(vat, CustomerService.INSTANCE.getCustomerByVat(vat).vat);
		assertEquals(telefone, CustomerService.INSTANCE.getCustomerByVat(vat).phoneNumber);
	}
	
	
	/*
	 * e) 
	 *  after deleting a certain costumer, its sales should be removed from
	 *  the database;
	 */
	@Test
	public void deleteCustomerVerifySalesDeletedTest() throws ApplicationException {
		final int VAT = 168027852;

		//conta numero de sales do customer
		int numberSales = SaleService.INSTANCE.getSaleByCustomerVat(VAT).sales.size();
		
		//adiciona uma nova sale ao customer
		SaleService.INSTANCE.addSale(VAT);		
		
		//conta numero de sales do customer 
		int numOfSales = SaleService.INSTANCE.getSaleByCustomerVat(VAT).sales.size();

		// verifica que existe no minimo uma sale para continuar o teste e 
		// verifica que as sales incrementaram uma apos adição 
		assertEquals(numberSales +1 , numOfSales);

		// remove o customer
		CustomerService.INSTANCE.removeCustomer(VAT);

		//  inicialmente nao era valido porque estava com um bug 
		// apos resolver o erro e implementar corretamente que remove as sales ao remover o customer
		
		// ja é valido que depois de remover já não existe sales para esse customer
		
		assertEquals(0, SaleService.INSTANCE.getSaleByCustomerVat(VAT).sales.size());
	}
	
	/*
	 * f) adding a new sale increases the total number of all sales by one;
	 */
	@Test
	public void increasesNumberSalesTest() throws ApplicationException {
		final int VAT = 168027852;

		int numberSales = SaleService.INSTANCE.getSaleByCustomerVat(VAT).sales.size();
		
		//Adiciona uma sale ao VAT
		SaleService.INSTANCE.addSale(VAT);

		//Conta numero de sales do customer
		int numberOfSales = SaleService.INSTANCE.getSaleByCustomerVat(VAT).sales.size();

		// valido que adicionou uma sale ao customer e aumenta o numero das sales
		assertEquals(numberSales +1 , numberOfSales);
	}
	
	
	//Add two extra tests concerning the expected behaviour of sales
	
	/*
	 * 1) Vai verificar se faz close numa sale
	 * 
	 */
	@Test
	public void verifyCloseSaleTest() throws ApplicationException{
		final int vat = 168027852;

		//Adiciona uma sale ao VAT
		SaleService.INSTANCE.addSale(vat);
		
		//Verifica que a sale foi criada e o seu status começa igual a "O" -- que significa que esta open
		assertEquals("O", SaleService.INSTANCE.getSaleByCustomerVat(vat).sales.get(0).statusId);
		
		//Vai buscar o id da sale criada
		int idNewSale = SaleService.INSTANCE.getSaleByCustomerVat(vat).sales.get(0).id;
		
		//Muda a sale para close
		SaleService.INSTANCE.updateSale(idNewSale);
		
		//Verifica que a sale foi fechada e o seu status é igual a "C" -- que significa que esta closed
		assertEquals("C", SaleService.INSTANCE.getSaleByCustomerVat(vat).sales.get(0).statusId);
	}
	
	/*
	 * 2) Teste que verifica que ja não é possivel criar uma sale para um customer que nao existe
	 * 
	 *  Apos resolver o erro na implementação do codigo e ter relatado no backlog 
	 *  Era um erro que que antigamente era possivel criar a sale para um customer que nao existia ainda
	 *   
	 */
	@Test
	public void newSaleForCustomerNonexistentTest() throws ApplicationException{
		int vat = 123456789;
		
		//Vai fazer a validação para um vat que nao existe na aplicação
		if(!hasClient(vat)) {
			
			//Verifica que ao adicionar uma sale ao VAT vai dar erro 
			assertThrows(ApplicationException.class, () -> {
				SaleService.INSTANCE.addSale(vat);
				});
			
			//Vai buscar o numero de sales daquele vat 
			int numberOfSales = SaleService.INSTANCE.getSaleByCustomerVat(vat).sales.size();
			
			//Vai verificar que o nao foi criada nenhuma sale, porque nao existe um customer com aquele vat
			assertEquals(0 , numberOfSales);
		}
	}	
	
	//and another two tests concerning sale deliveries.
	
	/*
	 * 1)	Teste que verifica que não é possível atribuir vários deliveries na mesma Sale,
	 * 		apos ter resolvido o bug que reportei, o teste passa
	 */
	@Test
	public void multipleDeliveriesSameSale() throws ApplicationException{
		final int vat = 168027852;

		//Adiciona uma sale ao VAT
		SaleService.INSTANCE.addSale(vat);
		
		//Verifica que a sale foi criada 
		assertEquals(1, SaleService.INSTANCE.getSaleByCustomerVat(vat).sales.size());
		
		//Recupera todas as compras de um customer
		SalesDTO sales = SaleService.INSTANCE.getSaleByCustomerVat(vat);
				
		CustomerService.INSTANCE.addAddressToCustomer(vat, "Rua 25 de outubro");
		
		//Recupera todos os endereços de um customer, este customer ja é iniciado com um address atraves da DBSetupUtils 
		//mas foi adicionado outro em cima por isso tem dois 
		AddressesDTO addresses = CustomerService.INSTANCE.getAllAddresses(vat);
		
		//Verifica que o customer tem os dois endereços
		assertEquals(2,CustomerService.INSTANCE.getAllAddresses(vat).addrs.size());
		
		//Adiciona uma nova delivery 
		SaleService.INSTANCE.addSaleDelivery(sales.sales.get(0).id, addresses.addrs.get(0).id);
		
		//Verifica que o numero de encomendas aumentou 1
		assertEquals(1, SaleService.INSTANCE.getSalesDeliveryByVat(vat).sales_delivery.size());
		
		//Verifica que ao tentar criar uma delivery com a mesma sale nao é possivel 
		assertThrows(ApplicationException.class, () -> {
			SaleService.INSTANCE.addSaleDelivery(sales.sales.get(0).id, addresses.addrs.get(0).id);
		});
		
		//Verifica que ao tentar criar uma delivery com a mesma sale e outro address nao é possivel também
		assertThrows(ApplicationException.class, () -> {
			SaleService.INSTANCE.addSaleDelivery(sales.sales.get(0).id, addresses.addrs.get(1).id);
		});
		
		//Verifica que o numero de encomendas se manteve igual
		assertEquals(1, SaleService.INSTANCE.getSalesDeliveryByVat(vat).sales_delivery.size());
	}

	
	/*
	 * 2)
	 * Teste que verifica que ao adicionar uma delivery, incrementa por 1 o numero total de deliveries 
	 */
	@Test
	public void increasesDeliveriesTest() throws ApplicationException {
		final int VAT = 168027852;

		//Adiciona uma nova compra
		SaleService.INSTANCE.addSale(VAT);
		
		//Recupera todas as compras de um customer
		SalesDTO sales = SaleService.INSTANCE.getSaleByCustomerVat(VAT);
		
		//Recupera todos os endereços de um customer
		AddressesDTO addresses = CustomerService.INSTANCE.getAllAddresses(VAT);

		//Conta o número de deliveries antes de adicionar uma nova
		int deliveriesAntes = SaleService.INSTANCE.getSalesDeliveryByVat(VAT).sales_delivery.size();

		//Adiciona uma nova encomenda
		SaleService.INSTANCE.addSaleDelivery(sales.sales.get(0).id, addresses.addrs.get(0).id);

		//Verifica que o numero de deliveries aumentou um
		assertEquals(deliveriesAntes + 1, SaleService.INSTANCE.getSalesDeliveryByVat(VAT).sales_delivery.size());
	}
	
	
		
}
