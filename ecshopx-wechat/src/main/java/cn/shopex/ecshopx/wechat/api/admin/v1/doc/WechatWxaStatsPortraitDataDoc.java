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
 * 仅 OpenAPI 文档；用户画像成功 data（微信 getweanalysisappiduserportrait 响应透传 + 处理）。
 * 固定可证键：ref_date（微信原样）、visit_uv_new / visit_uv（子对象处理见 WechatWxaStatsPortraitVisit：维度行过滤/排序/devices 聚合 + total 追加）。
 * 其余键微信定义原样透传；响应非对象 → 空对象。
 */
@Schema(name = "WechatWxaStatsPortraitData")
public class WechatWxaStatsPortraitDataDoc {

	@Schema(description = "统计日期（微信透传，原样格式）", example = "20261203-20261203")
	public String ref_date;

	@Schema(description = "新用户画像（维度处理 + total 追加）")
	public WechatWxaStatsPortraitVisitDoc visit_uv_new;

	@Schema(description = "活跃用户画像（维度处理 + total 追加）")
	public WechatWxaStatsPortraitVisitDoc visit_uv;
}
