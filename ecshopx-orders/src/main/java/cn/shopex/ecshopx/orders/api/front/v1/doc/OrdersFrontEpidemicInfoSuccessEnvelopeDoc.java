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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 疫情登记信息成功信封（标准 ApiResult，front WxappOrderController.epidemicRegisterInfo）。
 * 证据：WxappEpidemicRegisterInfoService.epidemicRegisterInfo ——
 * order_epidemic_register 按 company+user+is_use=1 计数；total_count=0 → list=[]；
 * 否则取**首页 5 条**（id 降序），行恒 17 键（name/mobile/cert_id **解密明文**，SensitiveFieldEncryptor.decrypt）。
 * data 恒 2 键 {total_count,list}。只读无副作用；无业务失败分支（company_id/user_id≤0 → 真实 401）。
 */
@Schema(name = "OrdersFrontEpidemicInfoSuccessEnvelope")
public class OrdersFrontEpidemicInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登记信息聚合（恒 2 键）")
	public OrdersFrontEpidemicInfoDataDoc data;

	@Schema(name = "OrdersFrontEpidemicInfoData")
	public static class OrdersFrontEpidemicInfoDataDoc {

		@Schema(description = "登记总数（company+user+is_use=1 计数）", example = "1")
		public Long total_count;

		@Schema(description = "登记行数组（**首页 5 条**，id 降序；空 []）")
		public List<OrdersFrontEpidemicInfoRowDoc> list;
	}

	@Schema(name = "OrdersFrontEpidemicInfoRow", description = "疫情登记行（恒 17 键；name/mobile/cert_id 解密明文）")
	public static class OrdersFrontEpidemicInfoRowDoc {

		@Schema(description = "登记 ID", example = "1")
		public Long id;

		@Schema(description = "订单 ID（可 null）", example = "8001")
		public Long order_id;

		@Schema(description = "会员 ID", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID（Int）", example = "38")
		public Integer company_id;

		@Schema(description = "店铺 ID（可 null）", example = "9")
		public Long distributor_id;

		@Schema(description = "姓名（**解密明文**）", example = "张三")
		public String name;

		@Schema(description = "手机号（**解密明文**）", example = "13800000000")
		public String mobile;

		@Schema(description = "证件号（**解密明文**）", example = "310101199001011234")
		public String cert_id;

		@Schema(description = "体温（字符串，可 null）", example = "36.5")
		public String temperature;

		@Schema(description = "职业（可 null）", example = "null")
		public String job;

		@Schema(description = "症状（可 null）", example = "null")
		public String symptom;

		@Schema(description = "症状描述（可 null）", example = "null")
		public String symptom_des;

		@Schema(description = "是否风险地区（Int，可 null）", example = "0")
		public Integer is_risk_area;

		@Schema(description = "是否启用（本端点恒 1）", example = "1")
		public Integer is_use;

		@Schema(description = "下单时间（Unix 秒，可 null）", example = "1764892800")
		public Integer order_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
		public Integer updated;
	}
}