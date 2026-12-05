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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购订单改收货地址请求体（@FlexibleBody Map；query/form 合并 JSON body 优先；**8 键白名单其余忽略**）。
 * 校验次序：receiver_zip 归一（非 ^\d{6}$ → 000000）→ JWT → order_id Long → jakarta Validator（按 name/mobile/state/city/district/address 字段序取首个违规文案）→ 422。
 * name/state/city/district 正则 ^[a-zA-Z0-9\u4e00-\u9fa5]+$（不含空格/标点）。
 */
@Schema(name = "EmployeeOrderReceiverBody", description = "改收货地址请求（8 键白名单）")
public class EmployeeOrderReceiverBodyDoc {

	@Schema(description = "订单号（必填 Long；缺失/空白/非数字 → 嵌入 422 请填写订单号）", example = "202311010001")
	public Long order_id;

	@Schema(description = "收货人姓名（必填；仅字母数字中文正则；违规 → 422 请填写正确的收货人姓名）", example = "张三")
	public String receiver_name;

	@Schema(description = "联系方式（必填非空白；违规 → 422 请填写联系方式）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "省份（必填；仅字母数字中文；违规 → 422 请填写正确的省份）", example = "上海市")
	public String receiver_state;

	@Schema(description = "城市（必填；仅字母数字中文；违规 → 422 请填写正确的城市）", example = "上海市")
	public String receiver_city;

	@Schema(description = "地区（必填；仅字母数字中文；违规 → 422 请填写正确的地区）", example = "浦东新区")
	public String receiver_district;

	@Schema(description = "详细地址（必填非空白；违规 → 422 请填写正确的详细地址）", example = "示例路1号")
	public String receiver_address;

	@Schema(description = "邮编（可选；非 6 位数字自动归一 000000，不报错）", example = "200120")
	public String receiver_zip;
}
