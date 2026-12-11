package com.servicehub.api.service;

import com.servicehub.api.domain.RequestStatus;
import com.servicehub.api.domain.Review;
import com.servicehub.api.domain.ReviewRepository;
import com.servicehub.api.domain.Role;
import com.servicehub.api.domain.ServiceOffering;
import com.servicehub.api.domain.ServiceOfferingRepository;
import com.servicehub.api.domain.ServiceOrder;
import com.servicehub.api.domain.ServiceOrderRepository;
import com.servicehub.api.domain.UserAccount;
import com.servicehub.api.domain.UserAccountRepository;
import com.servicehub.api.security.AuthPrincipal;
import com.servicehub.api.web.dto.CreateOrderRequest;
import com.servicehub.api.web.dto.CreateServiceRequest;
import com.servicehub.api.web.dto.OrderResponse;
import com.servicehub.api.web.dto.ReviewRequest;
import com.servicehub.api.web.dto.ReviewResponse;
import com.servicehub.api.web.dto.ServiceResponse;
import com.servicehub.api.web.error.ApiProblemException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarketplaceService {

    private final UserAccountRepository users;
    private final ServiceOfferingRepository services;
    private final ServiceOrderRepository orders;
    private final ReviewRepository reviews;

    public MarketplaceService(
            UserAccountRepository users,
            ServiceOfferingRepository services,
            ServiceOrderRepository orders,
            ReviewRepository reviews) {
        this.users = users;
        this.services = services;
        this.orders = orders;
        this.reviews = reviews;
    }

    @Transactional
    public ServiceResponse createService(AuthPrincipal actor, CreateServiceRequest request) {
        if (actor.role() != Role.PROVIDER) {
            throw ApiProblemException.forbidden("Somente prestadores podem publicar serviços.");
        }
        ServiceOffering service = new ServiceOffering();
        service.setTitle(request.title().trim());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setCategory(request.category());
        service.setProvider(load(actor));
        service.setActive(true);
        return ServiceResponse.from(services.save(service));
    }

    @Transactional
    public OrderResponse hire(AuthPrincipal actor, CreateOrderRequest request) {
        if (actor.role() != Role.CLIENT) {
            throw ApiProblemException.forbidden("Somente clientes podem contratar um serviço.");
        }
        ServiceOffering service = services.findById(request.serviceId())
                .orElseThrow(() -> ApiProblemException.notFound("Serviço não encontrado."));
        if (!service.isActive()) {
            throw ApiProblemException.conflict(
                    "inactive-service",
                    "Serviço indisponível",
                    "Este serviço não está aceitando contratações.");
        }
        ServiceOrder order = new ServiceOrder();
        order.setService(service);
        order.setClient(load(actor));
        order.setStatus(RequestStatus.PENDING);
        order.setScheduledAt(request.scheduledAt());
        order.setNotes(request.notes());
        order.setTotalPrice(service.getPrice());
        return OrderResponse.from(orders.save(order));
    }

    @Transactional
    public OrderResponse changeStatus(AuthPrincipal actor, Long orderId, RequestStatus next) {
        ServiceOrder order = loadOrder(orderId);
        UserAccount provider = order.getService().getProvider();
        if (actor.role() != Role.PROVIDER || !provider.getId().equals(actor.id())) {
            throw ApiProblemException.forbidden("Somente o prestador deste serviço pode alterar a ordem.");
        }
        if (!canMove(order.getStatus(), next)) {
            throw ApiProblemException.conflict(
                    "invalid-transition",
                    "Transição inválida",
                    "Não é possível mudar o status de " + order.getStatus() + " para " + next + ".");
        }
        order.setStatus(next);
        return OrderResponse.from(order);
    }

    @Transactional
    public ReviewResponse review(AuthPrincipal actor, Long orderId, ReviewRequest request) {
        ServiceOrder order = loadOrder(orderId);
        if (actor.role() != Role.CLIENT || !order.getClient().getId().equals(actor.id())) {
            throw ApiProblemException.forbidden("Somente o cliente desta ordem pode avaliá-la.");
        }
        if (order.getStatus() != RequestStatus.COMPLETED) {
            throw ApiProblemException.conflict(
                    "invalid-transition",
                    "Ordem ainda não concluída",
                    "A avaliação só é permitida depois que o serviço for concluído.");
        }
        if (reviews.existsByRequest_Id(order.getId())) {
            throw ApiProblemException.conflict(
                    "duplicate-review",
                    "Avaliação já registrada",
                    "Esta ordem já possui uma avaliação.");
        }
        Review review = new Review();
        review.setRequest(order);
        review.setReviewer(load(actor));
        review.setRating(request.rating().shortValue());
        review.setComment(request.comment());
        return ReviewResponse.from(reviews.save(review));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> reviewsOf(Long serviceId, Pageable pageable) {
        if (!services.existsById(serviceId)) {
            throw ApiProblemException.notFound("Serviço não encontrado.");
        }
        return reviews.findByRequest_Service_Id(serviceId, pageable).map(ReviewResponse::from);
    }

    private UserAccount load(AuthPrincipal actor) {
        return users.findById(actor.id())
                .orElseThrow(() -> ApiProblemException.unauthorized("Sessão inválida."));
    }

    private ServiceOrder loadOrder(Long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> ApiProblemException.notFound("Ordem de serviço não encontrada."));
    }

    private static boolean canMove(RequestStatus from, RequestStatus to) {
        return switch (from) {
            case PENDING -> to == RequestStatus.ACCEPTED || to == RequestStatus.CANCELLED;
            case ACCEPTED -> to == RequestStatus.IN_PROGRESS || to == RequestStatus.CANCELLED;
            case IN_PROGRESS -> to == RequestStatus.COMPLETED || to == RequestStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
