package com.nv.bookingservice.service;


import com.nv.bookingservice.api.forms.DeleteCartTicketItemForm;
import com.nv.bookingservice.api.forms.UpdateCartForm;
import com.nv.bookingservice.api.view.CartDetailItemView;
import com.nv.bookingservice.api.view.CartView;
import com.nv.bookingservice.api.view.product.ProductCard;
import com.nv.bookingservice.api.view.product.ProductCardView;
import com.nv.bookingservice.model.document.Cart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/29/2025 - 1:32 PM
 * Description:
 */
public interface CartService {
    CartView addCart(List<Cart.Item> items);

    CartView getCart(String itemType, String langCode);

    CartView updateCart(UpdateCartForm updateCartForm);

    CartView deleteCart(List<String> itemIdList);

    CartDetailItemView getDetailItem(String itemId, String langCode);

    CartView deleteTicketItem(List<DeleteCartTicketItemForm> list);

    void updateExpiredTickets();

    Page<ProductCard> getProductCategory(Pageable pageable);


}
