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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；素材状态 data（微信 get_materialcount 响应剔除 errcode/errmsg **透传** + **恒 3 个 *_limit 键**）。
 * 已证透传键：image_count/news_count/video_count（limit 计算读取）；其余键（如 voice_count）微信定义透传。
 * image_limit=5000-image_count、news_limit=5000-news_count、video_limit=1000-video_count（对应 count 缺失 → 满额；count 非数字/超 int → 422「微信接口调用失败」）。
 */
@Schema(name = "WechatMaterialStatsData")
public class WechatMaterialStatsDataDoc {

	@Schema(description = "图片素材数（微信透传，已证键）", example = "12")
	public Integer image_count;

	@Schema(description = "图文素材数（微信透传，已证键）", example = "3")
	public Integer news_count;

	@Schema(description = "视频素材数（微信透传，已证键）", example = "1")
	public Integer video_count;

	@Schema(description = "图片剩余额度（**恒有**：5000-image_count，缺失 → 5000）", example = "4988")
	public Integer image_limit;

	@Schema(description = "图文剩余额度（恒有：5000-news_count，缺失 → 5000）", example = "4997")
	public Integer news_limit;

	@Schema(description = "视频剩余额度（恒有：1000-video_count，缺失 → 1000）", example = "999")
	public Integer video_limit;
}
