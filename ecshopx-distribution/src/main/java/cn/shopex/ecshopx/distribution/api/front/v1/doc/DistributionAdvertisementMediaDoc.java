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
 * 仅 OpenAPI 文档；广告媒体对象（url=media_url、type=media_type，null 归空串；行内与顶层 media 数组同构）。
 */
@Schema(name = "DistributionAdvertisementMedia")
public class DistributionAdvertisementMediaDoc {

	@Schema(description = "媒体地址（= media_url，null → 空串）", example = "https://cdn.example.com/ad1.jpg")
	public String url;

	@Schema(description = "媒体类型（= media_type，缺省 image）", example = "image")
	public String type;
}
