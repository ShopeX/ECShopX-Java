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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；share_id 参数响应（**非 ApiResult：控制器直接返回 {"data": ...}，无 code/msg**，
 * wechat front WxappController.getByShareId → WxappGetByShareIdService.getByShareId）。
 *
 * <p>数据源 **Redis 键 {company_id}_{share_id}**（shared 连接）里保存的分享载荷（JSON）。
 *
 * <p>**data 形态**：
 * <ul>
 *   <li>键缺失/空串 → **空数组 []**；解码后是**空对象** → 同样 **[]**</li>
 *   <li>JSON 解析失败 → **null**</li>
 *   <li>解码结果不是对象（数组/标量）→ **原样返回该 JSON 值**</li>
 *   <li>对象 → 分享载荷键透传；**含非 null 的 gu 时**追加导购富化键（见下）</li>
 * </ul>
 *
 * <p>**导购富化**：取 gu 按 "_" 切分的首段作为 work_userid，调用营销中心签名接口
 * basics.salesperson.info；返回非空时把其字段（distributor_id/dtid/name 等）**合并到顶层**，
 * 并追加 **salespersonInfo**（该接口原始返回）与 **distributorInfo**（按 infodata.store_bn 查到的门店行，
 * 形状同 distribution 的原始店铺行 73 键 + 条件 *_lang）。接口返回空则不富化。
 *
 * <p>**副作用**：调用外部营销中心 OpenAPI（签名请求）；其余只读 Redis/DB。
 */
@Schema(
		name = "WechatFrontGetByShareIdBody",
		description = "share_id 参数响应（裸 {data}；data 为分享载荷对象 / [] / null / 原样 JSON 值）")
public class WechatFrontGetByShareIdBodyDoc {

	@Schema(
			description = "分享载荷（对象含透传键与导购富化键；键缺失或空对象 → []；解析失败 → null）",
			oneOf = {WechatFrontGetByShareIdDataDoc.class, List.class},
			nullable = true)
	public Object data;

	@Schema(
			name = "WechatFrontGetByShareIdData",
			description = "分享载荷对象（gu 等键由写入方决定；下列为服务端可追加的富化键）")
	public static class WechatFrontGetByShareIdDataDoc {

		@Schema(
				description = "导购标识（**写入方透传**；形如 {work_userid}_{其它}，取首段查导购）",
				example = "zhangsan_1")
		public String gu;

		@Schema(description = "**富化键**：门店 ID（来自营销中心导购信息）", example = "12")
		public Long distributor_id;

		@Schema(description = "**富化键**：门店导购关联 ID（营销中心 dtid）", example = "34")
		public Object dtid;

		@Schema(description = "**富化键**：导购姓名（营销中心 name）", example = "张三")
		public String name;

		@Schema(
				description = "**富化键**：营销中心 basics.salesperson.info 的原始返回（键由该接口决定，含 infodata 等）",
				example = "{\"work_userid\":\"zhangsan\",\"infodata\":{\"store_bn\":\"S001\"}}")
		public Map<String, Object> salespersonInfo;

		@Schema(
				description = "**富化键**：按 infodata.store_bn 命中的门店行（形状同 distribution 原始店铺行：73 固定键 + 条件 *_lang）",
				example = "{\"distributor_id\":12,\"company_id\":38,\"name\":\"示例门店\"}")
		public Map<String, Object> distributorInfo;
	}
}
