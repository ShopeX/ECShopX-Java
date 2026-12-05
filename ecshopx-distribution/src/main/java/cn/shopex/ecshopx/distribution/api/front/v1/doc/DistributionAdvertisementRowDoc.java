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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大屏广告行（AdvertisementColumnNamesDataMapper.toColumnNamesData 11 键 + media = 12 键）。release_status 归一 Boolean（查询固定 true）；sort DESC, created DESC；不足 3 条复制末行补齐。
 */
@Schema(name = "DistributionAdvertisementRow")
public class DistributionAdvertisementRowDoc {

	@Schema(description = "广告 id", example = "1")
	public Long id;

	@Schema(description = "标题", example = "开业大促")
	public String title;

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "缩略图", example = "https://cdn.example.com/ad1_thumb.jpg")
	public String thumb_img;

	@Schema(description = "媒体地址", example = "https://cdn.example.com/ad1.jpg")
	public String media_url;

	@Schema(description = "发布时间（秒，可 null）", nullable = true, example = "1767225600")
	public Integer release_time;

	@Schema(description = "发布状态（恒 true，查询过滤）", example = "true")
	public Boolean release_status;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Integer created;

	@Schema(description = "排序（可 null，DESC）", nullable = true, example = "1")
	public Integer sort;

	@Schema(description = "店铺 id（店铺无已发布广告时回落 0 总部）", example = "1")
	public Long distributor_id;

	@Schema(description = "媒体类型（缺省 image）", example = "image")
	public String media_type;

	@Schema(description = "媒体对象（url/type）")
	public DistributionAdvertisementMediaDoc media;
}
