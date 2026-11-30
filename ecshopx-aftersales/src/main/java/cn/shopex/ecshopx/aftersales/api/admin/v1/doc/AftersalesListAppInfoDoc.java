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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；售后列表行 app_info（{@code AftersalesAdminAppInfoBuilder.buildAppInfo}，5 键）。
 */
@Schema(name = "AftersalesListAppInfo", description = "APP 展示信息（5 键）")
public class AftersalesListAppInfoDoc {

	@ArraySchema(
			schema = @Schema(implementation = AftersalesListAppButtonDoc.class),
			arraySchema =
					@Schema(
							description =
									"操作按钮：列表含 mark；progress=0→check+contact；=2→confirm+contact；其余→contact"))
	public List<AftersalesListAppButtonDoc> buttons;

	@Schema(
			description =
					"进度文案：0 等待商家处理-仅退款/退货退款；1 商家接受申请等待消费者回寄；2 消费者回寄/已到店退货；"
							+ "8 商家确认收货等待审核退款；3 售后已驳回；4 售后已处理；7 消费者已撤销；9 退款处理中；"
							+ "5 退款已驳回；6 已完成关闭；其余空串",
			example = "等待商家处理-退货退款")
	public String progress_msg;

	@Schema(
			description = "状态文案：0 待处理 / 1 处理中 / 2 已处理 / 3 已驳回 / 4 已关闭；其余空串",
			example = "待处理")
	public String status_msg;

	@Schema(description = "订单头信息（见 AftersalesListOrderInfo；查无订单为 {}）")
	public AftersalesListOrderInfoDoc order_info;

	@Schema(
			description = "创建时间格式化 yyyy-MM-dd HH:mm:ss（系统时区；create_time≤0 空串）",
			example = "2023-11-15 06:13:20")
	public String create_date;
}