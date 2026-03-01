package cst8218.olad0021.bouncergame.resource;

import cst8218.olad0021.bouncergame.ejb.AbstractFacade;
import cst8218.olad0021.bouncergame.entity.Bouncer;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.net.URI;
import java.util.List;

@Stateless
@Path("bouncer")
@Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
public class BouncerFacadeREST extends AbstractFacade<Bouncer> {

    @PersistenceContext(unitName = "bouncer-persistence")
    private EntityManager em;

    public BouncerFacadeREST() {
        super(Bouncer.class);
    }

    // -------------------------
    // GET
    // -------------------------
    @GET
    public Response findAllBouncers() {
        List<Bouncer> list = super.findAll();
        return Response.ok(list).build(); // 200
    }

    @GET
    @Path("{id}")
    public Response findBouncer(@PathParam("id") Long id) {
        Bouncer found = super.find(id);
        if (found == null) {
            return Response.status(Response.Status.NOT_FOUND).build(); // 404
        }
        return Response.ok(found).build(); // 200
    }

    // b) count resource (already basically done, but return Response)
    @GET
    @Path("count")
    @Produces(MediaType.TEXT_PLAIN)
    public Response countREST() {
        return Response.ok(String.valueOf(super.count())).build(); // 200
    }

    // -------------------------
    // POST /bouncer
    // -------------------------
    // c) if entity.id == null => create, return 201 + entity with generated id
    //    else => 400
    @POST
    public Response create(Bouncer entity, @Context UriInfo uriInfo) {
        if (entity == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Request body required.").build(); // 400
        }

        if (entity.getId() != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("id must be null when creating a new Bouncer.")
                    .build(); // 400
        }

        super.create(entity); // after persist, id should be generated

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(entity.getId()))
                .build();

        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(entity)
                .build(); // 201
    }

    // -------------------------
    // PUT /bouncer/{id}  (replace)
    // -------------------------
    @PUT
    @Path("{id}")
    public Response replace(@PathParam("id") Long id, Bouncer entity) {
        if (entity == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Request body required.").build(); // 400
        }

        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).build(); // 404
        }

        // Bad request if body has id and it doesn't match URL
        if (entity.getId() != null && !entity.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Body id must match URL id (or be null).")
                    .build(); // 400
        }

        // Replace semantics: the stored entity becomes the new one.
        // Ensure the entity has the correct id.
        entity.setId(id);

        // Reasonable defaults for non-nullable fields if missing.
        // TODO: adjust these to your Bouncer fields + constraints.
        applyDefaultsForPut(entity);

        super.edit(entity);
        
        return Response.ok(entity).build(); // 200
    }

    // f) PUT on root not allowed
    @PUT
    public Response putRootNotAllowed() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                .header("Allow", "GET,POST") // plus whatever you support
                .entity("PUT on /bouncer is not allowed.")
                .build(); // 405
    }
    
    @PATCH
    public Response patchRootNotAllowed() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                .header("Allow", "GET,POST") // plus whatever you support
                .entity("PATCH on /bouncer is not allowed.")
                .build(); // 405
    }

    // -------------------------
    // PATCH /bouncer/{id}  (partial update)
    // -------------------------
    @PATCH
    @Path("{id}")
    public Response patch(@PathParam("id") Long id, Bouncer patch) {
        if (patch == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Request body required.").build(); // 400
        }

        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).build(); // 404
        }

        // Bad request if body has id and it doesn't match URL
        if (patch.getId() != null && !patch.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Body id must match URL id (or be null).")
                    .build(); // 400
        }

        // Merge only non-null values from patch into existing
        mergeNonNull(existing, patch);

        super.edit(existing);
        return Response.ok(existing).build(); // 200
    }

    // -------------------------
    // DELETE /bouncer/{id}
    // -------------------------
    @DELETE
    @Path("{id}")
    public Response remove(@PathParam("id") Long id) {
        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).build(); // 404
        }
        super.remove(existing);
        return Response.noContent().build(); // 204
    }

    // -------------------------
    // Helpers
    // -------------------------
    private void mergeNonNull(Bouncer target, Bouncer patch) {
        if(patch.getSize() != null) target.setSize(patch.getSize());
        if(patch.getxPosition() != null)target.setxPosition(patch.getxPosition());
        if(patch.getyPosition() != null)target.setyPosition(patch.getyPosition());
        if(patch.getySpeed() != null) target.setySpeed(patch.getySpeed());
    }

    private void applyDefaultsForPut(Bouncer entity) {
        
        if (entity.getSize() == null) {
            entity.setSize(Bouncer.INITIAL_SIZE);
        }
        if (entity.getxPosition() == null) {
            entity.setxPosition(0.0);
        }
        if (entity.getyPosition() == null) {
            entity.setyPosition(0.0);
        }
        if (entity.getySpeed() == null)
            entity.setySpeed(Bouncer.MAX_SPEED);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}
