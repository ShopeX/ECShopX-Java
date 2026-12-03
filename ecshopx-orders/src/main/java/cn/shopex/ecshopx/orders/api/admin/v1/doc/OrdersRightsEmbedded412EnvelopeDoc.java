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
 * 仅 OpenAPI 文档；权益端点控制器直写嵌入 412 信封（**HTTP 仍 200**）：
 * RightsController.dingoEmbeddedError:380-385 直接构造 {data:{message,status_code:412}} 返回（不经异常处理器）。
 * 新增权益：请填写手机号 / 请选择新增权益的商品 / 当前手机号不是会员；
 * 权益延期：权益id必填 / 请填写延期日期 / 请填写此次操作备注；
 * 转赠权益：权益id必填 / 请填写手机号（权益 user_id null/0）/ 请填写转让手机号 / 当前转让手机号不是会员。
 */
@Schema(
		name = "OrdersRightsEmbedded412Envelope",
		description = "控制器直写业务校验失败（HTTP 200，data.status_code=412）")
public class OrdersRightsEmbedded412EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersRightsEmbedded412DataDoc data;

	@Schema(name = "OrdersRightsEmbedded412Data")
	public static class OrdersRightsEmbedded412DataDoc {

		@Schema(
				description =
						"错误文案：请填写手机号 / 请选择新增权益的商品 / 当前手机号不是会员 / 权益id必填 /"
								+ " 请填写延期日期 / 请填写此次操作备注 / 请填写转让手机号 / 当前转让手机号不是会员",
				example = "请填写手机号")
		public String message;

		@Schema(description = "嵌入状态码，固定 412（HTTP 仍为 200）", example = "412")
		public Integer status_code;
	}
}