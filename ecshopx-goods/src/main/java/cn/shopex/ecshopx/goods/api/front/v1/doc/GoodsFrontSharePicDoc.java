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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分享图行（buildWxappSharePics：pics 解码 URL 列表 + pics_create_qrcode 下标对齐 isCode）。
 */
@Schema(name = "GoodsFrontSharePic", description = "分享图（2 固定键）")
public class GoodsFrontSharePicDoc {

	@Schema(description = "图 URL（null 元素归一空串）", example = "https://cdn.example.com/p1.jpg")
	public String url;

	@Schema(description = "是否小程序码图（pics_create_qrcode JSON 数组按下标对齐；文本 true/布尔 true 才 true；缺失/解析失败 false）", example = "false")
	public Boolean isCode;
}
