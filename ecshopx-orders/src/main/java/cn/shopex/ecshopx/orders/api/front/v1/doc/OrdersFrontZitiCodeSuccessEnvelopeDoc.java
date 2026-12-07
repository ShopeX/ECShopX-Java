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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 自提码成功信封（标准 ApiResult，front WxappOrderController.getZitiQRCode）。
 * 证据：WxappOrderZitiQrCodeService.getZitiQRCode ——
 * **data 双形态**：
 * 1) 展示（result.user_id 与 claims.user_id 宽松等值）→ 基础 4 键 {user_id,barcode_url,qrcode_url,code}
 *    + 订单命中加 ziti_status（5 键）+ **pickup_code 恒追加**（提货码开关开且 code 非空 → 同 12 位码；否则 null）；
 *    order_id 非数字/查无 → 4 键空串骨架（user_id=""，claims.user_id 亦空/0 时展示）。
 * 2) **非本人/骨架不匹配 → data=[] 空数组**（emptyMask，见 Empty 信封）。
 * code=ziti_code+6 位随机（12 位）；图片内容 "ZT_"+code；barcode/qrcode 为 data:image/jpg;base64。
 * 副作用（GET 有写）：Redis 自提码映射 TTL 1800s；提货码开关开时镜像写 admin-pickupcode:{order}|{phone} TTL 1800s。
 */
@Schema(name = "OrdersFrontZitiCodeSuccessEnvelope")
public class OrdersFrontZitiCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "自提码数据（基础 4 键 + 条件 ziti_status + 恒追加 pickup_code）")
	public OrdersFrontZitiCodeDataDoc data;

	@Schema(name = "OrdersFrontZitiCodeData")
	public static class OrdersFrontZitiCodeDataDoc {

		@Schema(description = "订单用户 ID（命中为域 Long；骨架为空串）", example = "101")
		public Object user_id;

		@Schema(description = "条形码图片（data:image/jpg;base64；内容 ZT_+code；骨架空串）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
		public String barcode_url;

		@Schema(description = "二维码图片（data:image/jpg;base64；骨架空串）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
		public String qrcode_url;

		@Schema(description = "自提码（ziti_code+6 位随机=12 位；骨架空串）", example = "123456789012")
		public String code;

		@Schema(description = "自提状态（**条件键**：订单命中时输出，域原样 null → 空串）", example = "PENDING")
		public String ziti_status;

		@Schema(
				description = "提货码（**恒追加**：开关开且 code 非空 → 同 12 位长码并镜像写 admin-pickupcode；否则 **null**）",
				example = "123456789012")
		public String pickup_code;
	}

	/** emptyMask 空数组形态。 */
	@Schema(name = "OrdersFrontZitiCodeEmptyEnvelope", description = "自提码空数组信封（非本人/骨架不匹配，data 恒 []）")
	public static class OrdersFrontZitiCodeEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "恒 [] 空数组", oneOf = {OrdersFrontZitiCodeEmptyArrayDoc.class})
		public Object data;
	}

	@Schema(name = "OrdersFrontZitiCodeEmptyArray", description = "**恒 []**（result.user_id 与 claims.user_id 宽松不等，非对象）")
	public static class OrdersFrontZitiCodeEmptyArrayDoc extends java.util.ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}