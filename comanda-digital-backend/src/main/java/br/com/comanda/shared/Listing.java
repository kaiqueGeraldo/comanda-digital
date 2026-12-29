package br.com.comanda.shared;

import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.MultiValueMap;

public record Listing(NamedParameterJdbcTemplate db,Map<String,Object> params,int page,int size) {
    public static Listing parse(NamedParameterJdbcTemplate db,UUID tenant,MultiValueMap<String,String> query,String... filters) {
        var params=new HashMap<String,Object>();
        params.put("tenant",tenant);
        int page=0,size=20;
        for (var entry:query.entrySet()) {
            var key=entry.getKey();
            var values=entry.getValue();
            if (values.size()!=1 || values.getFirst()==null) throw ApiFailure.invalid("query");
            String value=values.getFirst();
            if (key.equals("page") || key.equals("size")) {
                if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid(key);
                if (key.equals("page")) page=Integer.parseInt(value);
                else size=Integer.parseInt(value);
            } else if (List.of(filters).contains(key)) params.put(key,value);
            else throw ApiFailure.invalid("query");
        }
        if (size<1 || size>100 || page>21474836) throw ApiFailure.invalid("query");
        params.put("size",size);
        params.put("offset",size*page);
        return new Listing(db,params,page,size);
    }

    public String filter(String name,String allowed,String expression) {
        if (!params.containsKey(name)) return "";
        if (!params.get(name).toString().matches(allowed)) throw ApiFailure.invalid(name);
        return " and "+expression+"=:"+name;
    }

    public Object list(String select,String from,String order) {
        return result(select+from+" order by "+order+" limit :size offset :offset",from);
    }

    public Object result(String sql,String from) {
        var total=db.queryForObject("select count(*) "+from,params,Long.class);
        return page(rows(sql),total);
    }

    public Object page(List<?> items,long total) {
        return Map.of("page",page,"size",size,"items",items,"totalElements",total);
    }

    public List<Map<String,Object>> rows(String sql) {
        var rows=db.queryForList(sql,params);
        rows.forEach(row->{ if ("PIZZA".equals(row.get("type"))) row.remove("price"); });
        rows.forEach(row->row.replaceAll((k,v)->v instanceof Timestamp t?t.toInstant():v));
        return rows;
    }
}
