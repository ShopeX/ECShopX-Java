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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存分销基础配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code BasicConfigController.saveBasicConfig} + {@code mergeInputLikeFlexibleResolver}
 * （application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * return_name/return_address/return_phone 必填（{@code BasicConfigSaveParamValidator.validateRequiredReturns}：
 * 缺失 → 控制器捕获 ResourceException 返回 200 {data:{message:请填写退换货收货人/地址/联系方式,status_code:422}}）；
 * limit_time 可选（数值字符串原样，否则 "0"）；limit_rebate 可选（×100 存储；非数值 → 嵌入 422 limit_rebate 格式不正确）。
 * is_buy/is_income_tax 由服务端强制（TRUE/"0），不读输入。
 */
@Schema(
		name = "DistributionBasicConfigSaveBody",
		description = "保存分销基础配置请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DistributionBasicConfigSaveBodyDoc {

	@Schema(
			description = "退换货收货人（**必填**；缺失 → 422 请填写退换货收货人）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String return_name;

	@Schema(
			description = "退换货地址（**必填**；缺失 → 422 请填写退换货地址）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "上海市...")
	public String return_address;

	@Schema(
			description = "退换货联系方式（**必填**；缺失 → 422 请填写退换货联系方式）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800000000")
	public String return_phone;

	@Schema(description = "限制时间（可选；数值字符串原样存储，否则 \"0\"）", example = "7")
	public Object limit_time;

	@Schema(description = "返利上限（可选；×100 存储；非数值 → 嵌入 422 limit_rebate 格式不正确；null/0 不更新该列）",
			example = "10")
	public Object limit_rebate;
}