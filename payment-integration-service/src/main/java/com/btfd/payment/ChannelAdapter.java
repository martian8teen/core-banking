package com.btfd.payment;


import com.btfd.common.*;
public interface ChannelAdapter {
    PaymentRequest adapt(SimulatorRequest request);
}
