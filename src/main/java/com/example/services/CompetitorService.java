package com.example.services;

import com.example.PersistenceManager;
import com.example.models.Competitor;
import com.example.models.CompetitorDTO;
import com.example.models.Product;
import java.util.List;
import java.util.ArrayList;
import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.ws.rs.GET;
import javax.ws.rs.OPTIONS;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.simple.JSONObject;

@Path("/competitors")
@Produces(MediaType.APPLICATION_JSON)
public class CompetitorService {

    EntityManager entityManager;

    public CompetitorService() {
        try {
            if (entityManager == null) {
                entityManager = PersistenceManager.getInstance().getEntityManagerFactory().createEntityManager();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        Query q = entityManager.createQuery("select u from Competitor u order by u.surname ASC");
        List<Competitor> competitors = q.getResultList();
        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(competitors).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCompetitor(CompetitorDTO competitor) {
        Competitor c = new Competitor();
        JSONObject rta = new JSONObject();
        c.setAddress(competitor.getAddress());
        c.setAge(competitor.getAge());
        c.setCellphone(competitor.getCellphone());
        c.setCity(competitor.getCity());
        c.setCountry(competitor.getCountry());
        c.setName(competitor.getName());
        c.setSurname(competitor.getSurname());
        c.setTelephone(competitor.getTelephone());
        // Require a product as per activity
        c.setProduct(competitor.getProduct());

        try {
            entityManager.getTransaction().begin();
            entityManager.persist(c);
            entityManager.getTransaction().commit();
            entityManager.refresh(c);
            rta.put("competitor_id", c.getId());
        } catch (Throwable t) {
            t.printStackTrace();
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            c = null;
        } finally {
        	entityManager.clear();
        	entityManager.close();
        }
        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(rta.toJSONString()).build();
    }
    
    @POST 
    @Path("/vehicle") 
    @Produces(MediaType.APPLICATION_JSON) 
    public Response createVehicle(CompetitorDTO competitor) { 
        Competitor c = new Competitor(); 
        JSONObject rta = new JSONObject(); 
        c.setAddress(competitor.getAddress()); 
        c.setAge(competitor.getAge()); 
        c.setCellphone(competitor.getCellphone()); 
        c.setCity(competitor.getCity()); 
        c.setCountry(competitor.getCountry()); 
        c.setName(competitor.getName()); 
        c.setSurname(competitor.getSurname()); 
        c.setTelephone(competitor.getTelephone()); 
        c.setVehicle(competitor.getVehicle()); 
        // Require a product as per activity
        c.setProduct(competitor.getProduct());

        try { 
            entityManager.getTransaction().begin(); 
            entityManager.persist(c); 
            entityManager.getTransaction().commit(); 
            entityManager.refresh(c); 
            rta.put("competitor_id", c.getId()); 
        } catch (Throwable t) { 
            t.printStackTrace(); 
            if (entityManager.getTransaction().isActive()) { 
                entityManager.getTransaction().rollback(); 
            } 
            c = null; 
        } finally { 
            entityManager.clear(); 
            entityManager.close(); 
        } 
        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(rta.toJSONString()).build(); 
    }  

    @GET 
    @Path("{name}") 
    @Produces(MediaType.APPLICATION_JSON) 
    public Response getCompetitorsByName(@PathParam("name") String name) { 
        TypedQuery<Competitor> query = (TypedQuery<Competitor>) entityManager.createQuery("SELECT c FROM Competitor c WHERE c.name = :name"); 
        List<Competitor> competitors = query.setParameter("name", name).getResultList(); 
        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(competitors).build(); 
    } 

    @GET 
    @Path("/products/all") 
    @Produces(MediaType.APPLICATION_JSON) 
    public Response getAllProducts() { 
        Query q = entityManager.createQuery("select p from Product p"); 
        List<Product> products = q.getResultList(); 
        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(products).build(); 
    }

    @GET 
    @Path("/startingwithA") 
    @Produces(MediaType.APPLICATION_JSON) 
    public Response getCompetitorsStartingWithA() { 
        // In NoSQL JPA string LIKE might not be fully supported depending on eclipselink. 
        // A safer way is to fetch all and filter, or use regex if supported, or use LIKE "A%".
        Query q = entityManager.createQuery("SELECT c FROM Competitor c WHERE c.name LIKE 'A%'");
        List<Competitor> competitors = q.getResultList(); 
        
        List<String> names = new ArrayList<String>();
        for(Competitor c : competitors) {
            names.add(c.getName());
        }

        return Response.status(200).header("Access-Control-Allow-Origin", "*").entity(names).build(); 
    }

    @OPTIONS
    public Response cors(@javax.ws.rs.core.Context HttpHeaders requestHeaders) {
        return Response.status(200).header("Access-Control-Allow-Origin", "*").header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS").header("Access-Control-Allow-Headers", "AUTHORIZATION, content-type, accept").build();
    }

}
