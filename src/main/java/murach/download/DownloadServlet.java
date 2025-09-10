package murach.download;

import java.io.IOException;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import murach.Util.CookieUtil;
import murach.business.User;
import murach.data.UserIO;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String action = req.getParameter("action");
		if (action == null) {
			action = "viewAlbums";
		}

		String url = "/index.jsp";
		if (action.equals("viewAlbums")) {
			url = "/index.jsp";
		} else if (action.equals("checkUser")) {
			url = checkUser(req, resp);
		} else if (action.equals("viewCookies")) {
			url = "/view_cookies.jsp";
		} else if (action.equals("deleteCookies")) {
			url = deleteCookies(req, resp);
		}

		getServletContext().getRequestDispatcher(url).forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String action = req.getParameter("action");

		String url = "/index.jsp";

		if (action.equals("registerUser")) {
			url = registerUser(req, resp);
		}

		getServletContext().getRequestDispatcher(url).forward(req, resp);
	}

	private String checkUser(HttpServletRequest req, HttpServletResponse resp) {
		String proCode = req.getParameter("productCode");
		HttpSession session = req.getSession();
		session.setAttribute("productCode", proCode);

		User user = (User) session.getAttribute("user");

		String url;

		if (user == null) {
			Cookie[] cookies = req.getCookies();
			String emailAdd = CookieUtil.getCookieValue(cookies, "emailsCookie");

			if (emailAdd == null || emailAdd.equals("")) {
				url = "/register.jsp";
			} else {
				ServletContext sc = getServletContext();
				String path = sc.getRealPath("WEB-INF/EmailList.txt");
				user = UserIO.getUser(emailAdd, path);
				session.setAttribute("user", user);
				url = "/" + proCode + "_download.jsp";
			}
		} else {
			url = "/" + proCode + "_download.jsp";
		}
		return url;

	}

	private String registerUser(HttpServletRequest req, HttpServletResponse res) {
		String email = req.getParameter("email");
		String firstName = req.getParameter("firstName");
		String lastName = req.getParameter("lastName");

		User user = new User(firstName, lastName, email);

		ServletContext sc = getServletContext();
		String path = sc.getRealPath("/WEB-INF/EmailList.txt");

		HttpSession session = req.getSession();
		session.setAttribute("user", user);

		// add a cookie that stores the user's email as a cookie
		Cookie c1 = new Cookie("emailCookie", email);
		c1.setMaxAge(60); // set age to 1 minute
		c1.setPath("/"); // allow entire app to access it
		res.addCookie(c1);

		// add a cookie that stores the user's email as a cookie
		Cookie c2 = new Cookie("firstNameCookie", email);
		c2.setMaxAge(60); // set age to 1 minute
		c2.setPath("/"); // allow entire app to access it
		res.addCookie(c2);
		
		String url = "/index.jsp";
		return url;
	}
	
	private String deleteCookies(HttpServletRequest request,
            HttpServletResponse response) {

        Cookie[] cookies = request.getCookies();
        for (Cookie cookie : cookies) {
            cookie.setMaxAge(0); //delete the cookie
            cookie.setPath("/"); //allow the download application to access it
            response.addCookie(cookie);
        }
        String url = "/delete_cookies.jsp";
        return url;
    }
}
