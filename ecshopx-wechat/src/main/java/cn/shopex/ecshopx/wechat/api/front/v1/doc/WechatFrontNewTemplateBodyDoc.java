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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；订阅消息模板响应（**非 ApiResult：控制器直接返回 {"data":{"template_id":[...]}}，无 code/msg**，
 * wechat front WxappController.getWxaNewTmpl → WxaTemplateMsgListService.listTemplateIds）。
 *
 * <p>**短路空态**：source_type 或 temp_name 为 null/空串/**字面 "0"**（**不 trim**）→ 直接
 * {"data":{"template_id":[]}}，**此时不校验 company**。
 *
 * <p>否则按 company_id + template_name=temp_name + is_open=true + scenes_name ∈ source_type 映射集合
 * 查 wxa_notice_template，返回 template_id 字符串数组（无命中 → []）。
 *
 * <p>**source_type → scenes 映射**（未知 source_type → []）：
 * logistics_order→paymentSucc/payOrdersRemind/orderDeliverySucc；
 * ziti_order→paymentSucc/payOrdersRemind/pickSuccess；
 * after_refund→aftersalesRefuse/aftersalesSuccess；
 * activity→reservationRemind/registrationResultNotice/registrationActivityNotice；
 * member→memberCreateSucc；coupon→userGetCardSucc；goods→goodsArrivalNotice；
 * member_signin→member_signin_reminder。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "WechatFrontNewTemplateBody",
		description = "订阅消息模板响应（裸 {data:{template_id:[...]}}，无 code/msg）")
public class WechatFrontNewTemplateBodyDoc {

	@Schema(description = "模板 ID 集合（恒 1 键）")
	public WechatFrontNewTemplateDataDoc data;

	@Schema(name = "WechatFrontNewTemplateData", description = "模板 ID 集合（template_id 恒在）")
	public static class WechatFrontNewTemplateDataDoc {

		@Schema(description = "微信订阅消息模板 ID 数组（短路/未知 source_type/无命中 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "模板 ID（字符串）"),
				schema = @Schema(implementation = String.class))
		public List<String> template_id;
	}
}
