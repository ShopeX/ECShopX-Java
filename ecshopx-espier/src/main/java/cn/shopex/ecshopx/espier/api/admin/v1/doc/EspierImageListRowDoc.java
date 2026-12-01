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
 * 仅 OpenAPI 文档；图片列表行（list 元素，16 键）。
 * 证据：{@code UploadImagesService.toImageListRowMap}（:863-885）逐键写入；类型来自 {@code UploadImages} 域；
 * image_cat_id null 归 0；image_type 缺省输出 item；disabled 归一 0/1；brief 为库内原值（可空）；
 * image_full_url 与 url 均为 {@code resolvePublicListItemUrl}（:887-892，按 storage 选 image/videos 盘；local 驱动按请求 Host 拼绝对 URL）。
 */
@Schema(name = "EspierImageListRow")
public class EspierImageListRowDoc {

	@Schema(description = "图片主键 ID", example = "1")
	public Long image_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "存储引擎（image/videos）", example = "image")
	public String storage;

	@Schema(description = "图片名称", example = "商品主图")
	public String image_name;

	@Schema(description = "图片简介（库内原值，可空）", example = "")
	public String brief;

	@Schema(description = "图片分类 ID（null 归 0 未分类）", example = "1")
	public Long image_cat_id;

	@Schema(description = "图片类型（item 商品 / aftersales 售后；null 输出 item）", example = "item")
	public String image_type;

	@Schema(description = "图片标识（不含域名的存储 key）", example = "1/2026/12/01/abc123.jpg")
	public String image_url;

	@Schema(description = "是否失效（0/1）", example = "0")
	public Integer disabled;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；可空）", example = "1700000000")
	public Integer updated;

	@Schema(description = "供应商 ID（缺省 0）", example = "0")
	public Long supplier_id;

	@Schema(description = "商户 ID（缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(
			description = "图片公网完整 URL（按 storage 选 image/videos 盘解析；local 驱动按请求 Host 拼绝对 URL）",
			example = "https://cdn.example.com/1/2026/12/01/abc123.jpg")
	public String image_full_url;

	@Schema(description = "图片公网完整 URL（与 image_full_url 同值）", example = "https://cdn.example.com/1/2026/12/01/abc123.jpg")
	public String url;
}