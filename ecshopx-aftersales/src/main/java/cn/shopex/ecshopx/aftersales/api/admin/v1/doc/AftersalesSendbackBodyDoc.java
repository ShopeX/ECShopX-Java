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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后管理员填写寄回信息请求体。控制器合并 query/form 与 JSON body（body 优先）后
 * **白名单仅取 aftersales_bn/corp_code/logi_no 三键**传入服务；receiver_address/receiver_mobile 虽被服务
 * 读取但白名单丢弃，存储恒为空串（文档如实标注）。company_id/operator 身份取自 JWT。
 */
@Schema(name = "AftersalesSendbackBody", description = "寄回信息入参（白名单 3 键生效；query/form 与 JSON body 合并，body 优先）")
public class AftersalesSendbackBodyDoc {

	@Schema(
			description = "售后单号（必填；缺失/空/\"0\" 报「售后单号必填」；查无报「没有售后信息」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "202311270000001")
	public Object aftersales_bn;

	@Schema(
			description = "物流公司编码（必填；缺失/空/\"0\" 报「物流公司不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "SF")
	public String corp_code;

	@Schema(
			description =
					"运单号（必填；trim 后长度须 6~30，否则报「物流单号不能为空,运单号不能小于6,运单号不能大于20」"
							+ "——文案上限写 20，代码实际按 30 校验）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "SF1234567890")
	public String logi_no;

	@Schema(
			description = "收货地址（服务支持但控制器白名单未透传：本端点传入会被丢弃，sendback_data.receiver_address 恒存空串）",
			example = "")
	public String receiver_address;

	@Schema(
			description = "收货手机号（服务支持但控制器白名单未透传：本端点传入会被丢弃，sendback_data.receiver_mobile 恒存空串）",
			example = "")
	public String receiver_mobile;
}