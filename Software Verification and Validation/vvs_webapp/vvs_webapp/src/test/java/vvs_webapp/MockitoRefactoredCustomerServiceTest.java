package vvs_webapp;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import webapp.persistence.*;
import webapp.services.*;

public class MockitoRefactoredCustomerServiceTest  {
	private RefactoredCustomerService customerService;
    private CustomerFinder customerFinderMock;
    private CustomerRowDataGateway customerRowDataGatewayMock;
    private AddressRowDataGateway addressRowDataGatewayMock;

    @Before
    public void setUp() {
        customerFinderMock = mock(CustomerFinder.class);
        customerRowDataGatewayMock = mock(CustomerRowDataGateway.class);
        addressRowDataGatewayMock = mock(AddressRowDataGateway.class);
        customerService = new RefactoredCustomerService(customerFinderMock, customerRowDataGatewayMock, addressRowDataGatewayMock);
    }

    /*
     * Testa o método getCustomerByVat da classe RefactoredCustomerService.
     * verifica se os métodos dos mocks foram chamados corretamente e se os resultados são esperados.
     */
    @Test
    public void testGetCustomerByVat() throws PersistenceException, ApplicationException {
        int vat = 168027852;
        CustomerRowDataGateway customerMock = mock(CustomerRowDataGateway.class);
        when(customerFinderMock.getCustomerByVATNumber(vat)).thenReturn(customerMock);
        when(customerMock.getCustomerId()).thenReturn(1);
        when(customerMock.getVAT()).thenReturn(vat);
        when(customerMock.getDesignation()).thenReturn("Test Customer");
        when(customerMock.getPhoneNumber()).thenReturn(961565113);

        // chamada do método sob teste
        CustomerDTO result = customerService.getCustomerByVat(vat);

        // verificaçao se os métodos dos mocks foram chamados corretamente
        verify(customerFinderMock, times(1)).getCustomerByVATNumber(vat);
        verify(customerMock, times(1)).getCustomerId();
        verify(customerMock, times(1)).getVAT();
        verify(customerMock, times(1)).getDesignation();
        verify(customerMock, times(1)).getPhoneNumber();

        // verificação dos resultados
        assertNotNull(result);
        assertEquals(1, result.id);
        assertEquals(vat, result.vat);
        assertEquals("Test Customer", result.designation);
        assertEquals(961565113, result.phoneNumber);
    }
    

}

