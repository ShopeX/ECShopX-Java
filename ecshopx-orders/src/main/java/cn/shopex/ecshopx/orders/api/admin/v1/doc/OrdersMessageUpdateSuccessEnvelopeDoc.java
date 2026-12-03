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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新消息（标记已读）成功信封（**标准 ApiResult**，{@code ApiResult.ok({result:"更新成功"})}，
 * OrderMessageController.updateMsg:162-164）。data 恒 1 键 result（字符串，固定「更新成功」；**0 行匹配也返回成功**）。
 * 副作用：UPDATE work_wechat_message SET is_read=1, up_time=当前秒 WHERE msg_type/company_id/operator_id/
 * distributor_id/is_read=0（+ 可选 content LIKE 片段；WorkWechatMessageService.updateMsg:175-195，无 @Transactional）。
 * @Activated(routeAlias="order.message.update")；@ShopLog 非 GET 操作员日志（尽力而为）。
 */
@Schema(name = "OrdersMessageUpdateSuccessEnvelope")
public class OrdersMessageUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public OrdersMessageUpdateDataDoc data;

	@Schema(name = "OrdersMessageUpdateData")
	public static class OrdersMessageUpdateDataDoc {

		@Schema(description = "固定文案「更新成功」（0 行匹配也返回）", example = "更新成功")
		public String result;
	}
}