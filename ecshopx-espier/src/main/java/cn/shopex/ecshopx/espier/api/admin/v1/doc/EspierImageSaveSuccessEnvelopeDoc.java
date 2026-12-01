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
 * 仅 OpenAPI 文档；保存图片成功信封（**标准 ApiResult**，{@code ApiResult.ok(resultMap)}，
 * UploadImagesController.saveImage:296-298）。data 为新建图片记录（16 键）。
 * 证据：{@code UploadImagesService.saveImage}（:160-179）逐键写入；类型来自 {@code UploadImages} 域；
 * brief 固定 ""；image_type 缺省输出 item；disabled 归一 0/1；image_full_url 与 url 均为
 * {@code resolvePublicImageUrl}（:909-914，local 驱动按请求 Host 拼绝对 URL，否则 image 盘公开 URL）。
 * 副作用：INSERT espier_uploadimages（仅保存记录，不上传文件）。
 * @Activated(routeAlias="espier.image.save")。
 */
@Schema(name = "EspierImageSaveSuccessEnvelope")
public class EspierImageSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建图片记录（16 键）")
	public EspierImageSaveDataDoc data;

	@Schema(name = "EspierImageSaveData")
	public static class EspierImageSaveDataDoc {

		@Schema(description = "图片主键 ID（自增）", example = "1")
		public Long image_id;

		@Schema(description = "公司 ID（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "存储引擎（image/videos）", example = "image")
		public String storage;

		@Schema(description = "图片名称", example = "商品主图")
		public String image_name;

		@Schema(description = "图片简介（本接口固定空字符串）", example = "")
		public String brief;

		@Schema(description = "图片分类 ID（缺省 0 未分类）", example = "1")
		public Long image_cat_id;

		@Schema(description = "图片类型（item 商品 / aftersales 售后；入参缺失时输出 item）", example = "item")
		public String image_type;

		@Schema(description = "图片标识（不含域名的存储 key）", example = "1/2026/12/01/abc123.jpg")
		public String image_url;

		@Schema(description = "是否失效（0/1；新建固定 0）", example = "0")
		public Integer disabled;

		@Schema(description = "店铺 ID（宽松解析，缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "供应商 ID（operator_type=supplier 时为 operator_id，否则 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "商户 ID（operator_type=merchant 时为 JWT merchant_id，否则 0）", example = "0")
		public Long merchant_id;

		@Schema(
				description = "图片公网完整 URL（服务端按 image_url 解析：local 驱动按请求 Host 拼绝对 URL，否则 image 盘公开 URL；非入参 image_full_url 原值）",
				example = "https://cdn.example.com/1/2026/12/01/abc123.jpg")
		public String image_full_url;

		@Schema(description = "图片公网完整 URL（与 image_full_url 同值）", example = "https://cdn.example.com/1/2026/12/01/abc123.jpg")
		public String url;
	}
}