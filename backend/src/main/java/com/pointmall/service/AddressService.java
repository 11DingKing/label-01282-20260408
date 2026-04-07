package com.pointmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pointmall.common.BusinessException;
import com.pointmall.entity.Address;
import com.pointmall.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressMapper addressMapper;

    public List<Address> list(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId).orderByDesc(Address::getIsDefault));
    }

    public void save(Long userId, Address address) {
        address.setUserId(userId);
        address.setDeleted(0);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            // 取消其他默认
            addressMapper.selectList(new LambdaQueryWrapper<Address>()
                    .eq(Address::getUserId, userId).eq(Address::getIsDefault, 1))
                    .forEach(a -> { a.setIsDefault(0); addressMapper.updateById(a); });
        }
        if (address.getId() == null) {
            addressMapper.insert(address);
        } else {
            addressMapper.updateById(address);
        }
    }

    public void delete(Long userId, Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) throw new BusinessException("地址不存在");
        addressMapper.deleteById(id);
    }
}
