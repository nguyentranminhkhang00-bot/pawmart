package vn.pawmart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.dto.AddressRequest;
import vn.pawmart.entity.Address;
import vn.pawmart.entity.AppUser;
import vn.pawmart.exception.ApiException;
import vn.pawmart.repository.AddressRepository;

import java.util.List;

@Service
public class AccountService {

    private final AddressRepository addresses;

    public AccountService(AddressRepository addresses) {
        this.addresses = addresses;
    }

    @Transactional(readOnly = true)
    public List<Address> addresses(AppUser user) {
        return addresses.findByUserIdOrderByDefaultAddressDescIdDesc(user.getId());
    }

    @Transactional
    public Address addAddress(AppUser user, AddressRequest req) {
        if (req.defaultAddress()) {
            addresses.findByUserIdOrderByDefaultAddressDescIdDesc(user.getId())
                    .forEach(a -> { a.setDefaultAddress(false); addresses.save(a); });
        }
        Address address = new Address();
        address.setUser(user);
        address.setReceiverName(req.receiverName());
        address.setPhone(req.phone());
        address.setLine(req.line());
        address.setWard(req.ward());
        address.setDistrict(req.district());
        address.setCity(req.city());
        address.setDefaultAddress(req.defaultAddress());
        return addresses.save(address);
    }

    @Transactional
    public void deleteAddress(AppUser user, Long id) {
        Address address = addresses.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy địa chỉ"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw ApiException.badRequest("Địa chỉ không thuộc tài khoản của bạn");
        }
        addresses.delete(address);
    }
}
