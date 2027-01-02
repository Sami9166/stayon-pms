package com.stayon.pms.domain.product.service;

import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.dto.ProductResponse;
import com.stayon.pms.domain.product.dto.ProductUpdateRequest;
import com.stayon.pms.domain.product.entity.Product;
import com.stayon.pms.domain.product.repository.ProductRepository;
import com.stayon.pms.domain.reservation.repository.ReservationRepository;
import com.stayon.pms.domain.roomtype.repository.RoomTypeRepository;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final RoomTypeRepository roomTypeRepository;
    private final ProductRepository productRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ProductResponse create(Long roomTypeId, ProductRequest request){
        if (!roomTypeRepository.existsById(roomTypeId)){
            throw new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND);
        }
        Product product = request.toProduct(roomTypeId);
        if (!product.hasRequiredTimes()){
            throw new CustomException(ErrorCode.INVALID_PRODUCT_TIME);
        }
        if (!product.fitsOpenHours()){
            throw new CustomException(ErrorCode.INVALID_OPERATING_HOURS);
        }

        Long id = productRepository.save(product);
        return ProductResponse.from(productRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND)));
    }

    public List<ProductResponse> findByRoomTypeId(Long roomTypeId){
        if (!roomTypeRepository.existsById(roomTypeId)){
            throw new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND);
        }
        List<Product> products = productRepository.findByRoomTypeId(roomTypeId);
        return products.stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse findById(Long id){
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Transactional
    public void update(Long id, ProductUpdateRequest request){
        if (request.isEmpty()){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }
        Product existing = productRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));
        Product updatedProduct = request.applyTo(existing);
        if (!updatedProduct.hasRequiredTimes()){
            throw new CustomException(ErrorCode.INVALID_PRODUCT_TIME);
        }
        if (!updatedProduct.fitsOpenHours()){
            throw new CustomException(ErrorCode.INVALID_OPERATING_HOURS);
        }
        int affectedRows = productRepository.update(id, updatedProduct);
        if (affectedRows == 0){
            throw new CustomException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }

    @Transactional
    public void delete(Long id){
        if (reservationRepository.existsByProductId(id)){
            throw new CustomException(ErrorCode.PRODUCT_HAS_RESERVATION);
        }
        int affectedRows = productRepository.deleteById(id);
        if (affectedRows == 0){
            throw new CustomException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }
}
