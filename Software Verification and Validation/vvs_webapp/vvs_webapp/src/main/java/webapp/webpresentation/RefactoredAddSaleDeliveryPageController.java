package webapp.webpresentation;


import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import webapp.persistence.AddressRowDataGateway;
import webapp.persistence.CustomerFinder;
import webapp.persistence.CustomerRowDataGateway;
import webapp.services.ApplicationException;
import webapp.services.RefactoredCustomerService;

public class RefactoredAddSaleDeliveryPageController extends PageController {
	private static final long serialVersionUID = 1L;

	@Override
    protected void process(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        CustomerFinder customerFinder = new CustomerFinder();
        CustomerRowDataGateway customerRowDataGateway = new CustomerRowDataGateway();
        AddressRowDataGateway addressRowDataGateway = new AddressRowDataGateway();

        RefactoredCustomerService cs = new RefactoredCustomerService(customerFinder, customerRowDataGateway, addressRowDataGateway);
        CustomerHelper ch = new CustomerHelper();
        request.setAttribute("helper", ch);

        try {
            String vat = request.getParameter("vat");
            String phone = request.getParameter("phone");
            String designation = request.getParameter("designation");
            if (isInt(ch, vat, "Invalid VAT number") && isInt(ch, phone, "Invalid phone number")) {
                int vatNumber = intValue(vat);
                int phoneNumber = intValue(phone);
                cs.addCustomer(vatNumber, designation, phoneNumber);
                ch.fillWithCustomer(cs.getCustomerByVat(vatNumber));
                request.getRequestDispatcher("CustomerInfo.jsp").forward(request, response);
            }
        } catch (ApplicationException e) {
            ch.addMessage("It was not possible to fulfill the request: " + e.getMessage());
            request.getRequestDispatcher("CustomerError.jsp").forward(request, response); 
        }
    }
}
