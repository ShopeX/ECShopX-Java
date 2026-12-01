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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存图片请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.saveImage}（:275-299）merged(query+body，body 覆盖) 后 remove("company_id")（仅 JWT 注入）；
 * {@code UploadImagesService.saveImage}（:75-180）：image_name 必填 ≤100 字符、storage 必填、image_url 必填（trim 后空白视为缺失；
 * 多条错误以「，」拼接 422）；image_type 可选 ≤20 字符；image_cat_id 可选 long（非法 → 422「图片分类ID格式不正确」，缺省 0）；
 * image_full_url 可选原样入库；distributor_id 宽松 long 解析（null/空白/非法 → 0）。
 * supplier_id/merchant_id 由 JWT operator_type 决定（supplier → operator_id；merchant → merchant_id；否则 0），非请求字段。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierImageSaveBody",
		description = "保存图片请求体（image_name/storage/image_url 必填；其余可选；company_id 被忽略仅取 JWT）")
public class EspierImageSaveBodyDoc {

	@Schema(
			description = "图片名称（必填；trim 后非空白且 ≤100 字符，否则 422「图片名称不能为空」/「图片名称不能超过100个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "商品主图")
	public String image_name;

	@Schema(
			description = "存储引擎（必填；trim 后非空白，否则 422「存储引擎不能为空」；如 image/videos）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "image")
	public String storage;

	@Schema(
			description = "图片标识（必填；不含域名的存储 key，trim 后非空白，否则 422「图片地址不能为空」；由上传接口预先返回）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1/2026/12/01/abc123.jpg")
	public String image_url;

	@Schema(
			description = "图片类型（可选；≤20 字符，否则 422「图片类型不能超过20个字符」；如 item 商品 / aftersales 售后；缺省输出 item）",
			example = "item")
	public String image_type;

	@Schema(
			description = "图片分类 ID（可选；long 字面量，非法 → 422「图片分类ID格式不正确」；缺失/空白 → 0 未分类）",
			example = "1")
	public Long image_cat_id;

	@Schema(
			description = "图片完整地址（可选；原样入库；**响应中的 image_full_url/url 为服务端按 image_url 解析的公网 URL，非本入参原值**）",
			example = "https://cdn.example.com/1/2026/12/01/abc123.jpg")
	public String image_full_url;

	@Schema(
			description = "店铺 ID（可选；宽松 long 解析：null/空白/非法 → 0）",
			example = "0")
	public Long distributor_id;
}