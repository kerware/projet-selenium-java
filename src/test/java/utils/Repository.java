package utils;

import java.util.HashMap;
import java.util.Map;

public class Repository {

    private Map<String,String> _repository = new HashMap<>();

    public void addComponent( String businessName, String xPath ) {
        _repository.put( businessName , xPath );
    }

    public String getXPathComponent( String businessName ) {
        return _repository.get( businessName );
    }
}
