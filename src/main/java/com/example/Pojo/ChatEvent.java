package com.example.Pojo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatEvent {
    /*
    * 事件数据
    * */
    private Object eventDate;
    /*
    * 事件类型 1数据  2停止   3参数
    * */
    private int eventType;


}
