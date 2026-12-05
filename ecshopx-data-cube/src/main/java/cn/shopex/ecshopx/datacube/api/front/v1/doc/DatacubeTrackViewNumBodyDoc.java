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


package cn.shopex.ecshopx.datacube.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；统计浏览人数 JSON 请求体（@FlexibleBody required=false Map，TrackController.addViewNum 读取的固定 3 键）。证据：TrackController.addViewNum merged.get(monitor_id/source_id/open_id)；scalarString 数组取首元素、其他 toString，随后 trim。非法 JSON（required=false）被 resolver 吞掉 → null 回落 query/form；三键缺失/非法均静默成功（TrackViewNumService 守卫）。
 */
@Schema(name = "DatacubeTrackViewNumBody")
public class DatacubeTrackViewNumBodyDoc {

	@Schema(description = "监测点 id（本租户 monitors 已注册；非正整数/未注册 → 静默丢弃不计数）", example = "77")
	public String monitor_id;

	@Schema(description = "来源 id（本租户 sources 已注册；非正整数/未注册 → 静默丢弃不计数）", example = "5")
	public String source_id;

	@Schema(description = "微信 open_id（UV bloom 去重键；空串也参与去重；命中 wechat_users 时另计会员访客）", example = "open-1")
	public String open_id;
}
