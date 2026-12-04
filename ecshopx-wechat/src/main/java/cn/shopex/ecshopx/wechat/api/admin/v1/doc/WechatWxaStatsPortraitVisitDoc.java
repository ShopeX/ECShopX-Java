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
 * 仅 OpenAPI 文档；用户画像 data.visit_uv_new / data.visit_uv 子对象（微信对象透传 + 服务端处理）。
 * 6 维度键（genders/province/city/platforms/devices/ages）：值为数组时按维度行规则处理（见 WechatWxaStatsPortraitDimRow）；非数组键原样。
 * **total 恒追加**：{维度: 处理后各行 value 之和}（double；仅统计值为数组的维度）。
 */
@Schema(name = "WechatWxaStatsPortraitVisit")
public class WechatWxaStatsPortraitVisitDoc {

	@Schema(description = "性别分布（处理后的维度行数组）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> genders;

	@Schema(description = "省份分布（处理后的维度行数组）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> province;

	@Schema(description = "城市分布（处理后的维度行数组）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> city;

	@Schema(description = "终端分布（处理后的维度行数组）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> platforms;

	@Schema(description = "机型分布（未知移末尾；>9 行 → 前 9 + 其他聚合行）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> devices;

	@Schema(description = "年龄分布（处理后的维度行数组）")
	public java.util.List<WechatWxaStatsPortraitDimRowDoc> ages;

	@Schema(description = "各维度合计（恒追加；键为上述数组维度，值为 double 合计）", example = "{\"genders\":60.0,\"province\":60.0,\"city\":60.0,\"platforms\":60.0,\"devices\":60.0,\"ages\":60.0}")
	public java.util.Map<String, Double> total;
}
