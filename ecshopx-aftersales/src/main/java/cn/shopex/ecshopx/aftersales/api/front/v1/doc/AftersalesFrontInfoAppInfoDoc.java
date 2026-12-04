/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；app_info（恒 5 键）。buttons：isDetail=true 无 mark；progress=0 → [check,contact]；progress=2 → [confirm,contact]；其他 → [contact]。
 * status_msg：0 待处理/1 处理中/2 已处理/3 已驳回/4 已关闭/其他 ""。progress_msg 按 progress 0/1/2/8/3/4/7/9/5/6 映射（2 时 offline → 消费者已到店退货）。create_date=create_time 格式化（yyyy-MM-dd HH:mm:ss；0 → ""）。
 */
@Schema(name = "AftersalesFrontInfoAppInfo")
public class AftersalesFrontInfoAppInfoDoc {

	@Schema(description = "按钮数组（元素 {type,name}；check 处理售后 / confirm 确认收货 / contact 联系客户）", example = "[{\"type\":\"check\",\"name\":\"处理售后\"},{\"type\":\"contact\",\"name\":\"联系客户\"}]")
	public java.util.List<Object> buttons;

	@Schema(description = "进度文案（10 枚举映射；其他空串）", example = "等待商家处理")
	public String progress_msg;

	@Schema(description = "状态文案（5 枚举映射；其他空串）", example = "待处理")
	public String status_msg;

	@Schema(description = "订单信息（同 order_info 122 键；无订单 → {}）")
	public AftersalesFrontInfoOrderInfoDoc order_info;

	@Schema(description = "创建时间文本（create_time>0 格式化；否则空串）", example = "2026-01-01 00:00:00")
	public String create_date;
}
