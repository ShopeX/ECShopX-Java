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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大屏首屏广告 payload（data 恒为单元素数组 [payload]）。有广告：total_count **恒 3**（不足复制末行补齐至 3；超过 3 也写 3 但 list 为全部实际行）+ list（12 键行）+ thumb_img 数组 + media 数组；无广告（店铺与总部均无）：仅 {total_count:0,list:[]}（**无 thumb_img/media 键**）。
 */
@Schema(name = "DistributionAdvertisementPayload")
public class DistributionAdvertisementPayloadDoc {

	@Schema(description = "条数（有广告恒 3；无广告 0）", example = "3")
	public Integer total_count;

	@Schema(description = "广告行数组（12 键；不足 3 复制末行）")
	@ArraySchema(schema = @Schema(implementation = DistributionAdvertisementRowDoc.class))
	public List<Object> list;

	@Schema(description = "缩略图数组（与 list 等长；无广告时缺失本键）")
	@ArraySchema(schema = @Schema(type = "string"))
	public List<Object> thumb_img;

	@Schema(description = "媒体对象数组（与 list 等长；无广告时缺失本键）")
	@ArraySchema(schema = @Schema(implementation = DistributionAdvertisementMediaDoc.class))
	public List<Object> media;
}
