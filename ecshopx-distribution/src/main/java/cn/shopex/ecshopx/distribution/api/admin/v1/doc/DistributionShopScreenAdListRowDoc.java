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
 * 仅 OpenAPI 文档；开屏广告列表行（AdvertisementColumnNamesDataMapper.toColumnNamesData:27-41）。恒 11 键。
 * release_status 归一为 Boolean（Boolean.TRUE.equals）；release_time/sort 可空。类型证据：Advertisement 域。
 */
@Schema(name = "DistributionShopScreenAdListRow", description = "开屏广告列表行（恒 11 键）")
public class DistributionShopScreenAdListRowDoc {

	@Schema(description = "广告 ID", example = "1")
	public Long id;

	@Schema(description = "标题", example = "示例广告")
	public String title;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "缩略图", example = "https://cdn.example.com/thumb.jpg")
	public String thumb_img;

	@Schema(description = "图片/视频地址", example = "https://cdn.example.com/media.jpg")
	public String media_url;

	@Schema(description = "发布时间（Unix 秒，可空）", nullable = true, example = "1700000000")
	public Integer release_time;

	@Schema(description = "发布状态（归一 Boolean）", example = "true")
	public Boolean release_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "排序（可空）", nullable = true, example = "1")
	public Integer sort;

	@Schema(description = "店铺（分销员）ID（总部为 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "媒体类型（image/video）", example = "image")
	public String media_type;
}