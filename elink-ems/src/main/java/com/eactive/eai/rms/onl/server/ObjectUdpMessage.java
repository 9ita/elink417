package com.eactive.eai.rms.onl.server;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.net.InetSocketAddress;

/**
 * 응답을 위해 sender정보를 포함함.
 */
@Getter
@AllArgsConstructor
public class ObjectUdpMessage<T> {

    private final T data; // com.eactive.eai.rms.onl.vo.AdaptersVO 같은 Serialized 된 Client에서 보내는 정보
    private final InetSocketAddress sender; // Sender Client 정보

}
