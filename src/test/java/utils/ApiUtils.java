package utils;


import java.util.HashMap;
import java.util.Map;

public class ApiUtils {

    public static Map<String, String> criarUsuarioJson(String userName, String password) {
        Map<String, String> user = new HashMap<>();
        user.put("userName", userName);
        user.put("password", password);
        return user;
    }



}

