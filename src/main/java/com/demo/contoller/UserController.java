package com.demo.contoller;

import java.security.Principal;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.demo.model.Cart;
import com.demo.model.Product;
import com.demo.model.UserDtls;
import com.demo.repositiry.UserDtlsRepository;
import com.demo.service.CartService;
import com.demo.service.ProductOrderService;
import com.demo.service.UserService;
import com.demo.model.ProductOrder;
import com.demo.util.OrderStatus;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.demo.model.OrderRequest;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CartService cartservice;
	
	@Autowired
	private ProductOrderService productOrderService;
	
	@GetMapping("/")
	public String user() {
		return "user/user";
	}
	
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartservice.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}else {
			m.addAttribute("user",null);
		}

//		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
//		m.addAttribute("categorys", allActiveCategory);
	}
	
	@GetMapping("/addCart")
	public String addcart(@RequestParam Integer pid, @RequestParam Integer uid,HttpSession session) {
		Cart saveCart=cartservice.saveCart(pid, uid);
		
		if(ObjectUtils.isEmpty(saveCart)) {
			session.setAttribute("errorMsg", "product is not added in the cart");
		}else {
			session.setAttribute("successMsg", "Product is successfully added int the cart");
		}
		return "redirect:/product/" + pid;
		}
	
	@GetMapping("/cart")
	public String loadCartPage(Principal p, Model m) {

		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartservice.getCartsByUser(user.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "/user/cart";
	}
	
	@GetMapping("/cartQuantityUpdate")
	public String updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid) {
		cartservice.updateQuantity(sy, cid);
		return "redirect:/user/cart";
	}
	
	private UserDtls getLoggedInUserDetails(Principal p) {
		String email=p.getName();
		UserDtls userDtls = userService.getUserByEmail(email);
		return userDtls;
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartservice.getCartsByUser(user.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			Double totalOrderPrice = orderPrice + (orderPrice > 499 ? 0 : 100) + 21;
			m.addAttribute("orderPrice", orderPrice);
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "/user/order";
	}

	@PostMapping("/save-order")
	public String saveOrder(@ModelAttribute OrderRequest request, Principal p, 
			Model model, HttpSession session) throws Exception {
	    UserDtls user = getLoggedInUserDetails(p);

	    if (request.getPaymentType().equals("ONLINE")) {
	        // Save request in session for use after Razorpay payment
	       
	        session.setAttribute("orderRequest", request);
	        model.addAttribute("amount", request.getTotalAmount());
	        model.addAttribute("user", user);
	        return "user/success"; // Razorpay checkout page
	    } else {
	        // Cash on delivery
	        productOrderService.saveOrder(user.getId(), request);
	        return "user/success";
	    }
	}

	@PostMapping("/razorpay-payment-success")
	public String razorpayPaymentSuccess(@RequestParam("razorpay_order_id") String razorpayOrderId,
	                                     @RequestParam("razorpay_payment_id") String razorpayPaymentId,
	                                     @RequestParam("razorpay_signature") String razorpaySignature,
	                                     HttpSession session,
	                                     Principal principal) throws Exception {

	    OrderRequest orderRequest = (OrderRequest) session.getAttribute("orderRequest");

	    if (orderRequest == null) {
	        // Possibly session expired or accessed directly
	        return "redirect:/user/cart";
	    }

	    // Add the Razorpay payment ID to the order
	    orderRequest.setPaymentId(razorpayPaymentId);
	    orderRequest.setPaymentType("ONLINE");

	    UserDtls user = getLoggedInUserDetails(principal);
	    productOrderService.saveOrder(user.getId(), orderRequest);

	    // Cleanup
	    session.removeAttribute("orderRequest");

	    return "user/success"; // You must have this HTML file!
	}
	
	@PostMapping("/save-order-temp")
	@ResponseBody
	public String saveOrderTemp(@ModelAttribute OrderRequest request, HttpSession session, Principal p) {
	    session.setAttribute("orderRequest", request);
	    return "saved";
	}
	
	@GetMapping("/user-orders")
	public String myOrder(Model m, Principal p) {
		UserDtls loginUser = getLoggedInUserDetails(p);
		List<ProductOrder> orders = productOrderService.getOrdersByUser(loginUser.getId());
		m.addAttribute("orders", orders);
		return "/user/my_orders";
	}
	
	@GetMapping("/update-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, HttpSession session) {

		OrderStatus[] values = OrderStatus.values();
		String status = null;

		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
			}
		}

		ProductOrder updateOrder = productOrderService.updateOrderStatus(id, status);
		
	

		if (!ObjectUtils.isEmpty(updateOrder)) {
			session.setAttribute("succMsg", "Status Updated");
		} else {
			session.setAttribute("errorMsg", "status not updated");
		}
		return "redirect:/user/user-orders";
	}
	
	@GetMapping("/profile")
	public String profile() {
		return "/user/profile";
	}
	
	@PostMapping("/updateProfile")
	public String updateProfile(@ModelAttribute UserDtls user, 
	                            @RequestParam("img") MultipartFile img,
	                            Principal principal,
	                            HttpSession session) {
		   String email = principal.getName();
		    UserDtls loggedInUser = userService.getUserByEmail(email);

		    // Set the correct ID on the user object
		    user.setId(loggedInUser.getId());

		    UserDtls updated = userService.updateUserProfile(user, img);
		    session.setAttribute("msg", "Profile updated successfully");
	    // your update logic here
	    return "redirect:/user/profile"; // or appropriate view
	}

}
