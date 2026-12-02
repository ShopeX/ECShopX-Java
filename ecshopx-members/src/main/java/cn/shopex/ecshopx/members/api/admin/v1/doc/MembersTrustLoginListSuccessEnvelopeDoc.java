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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；信任登录列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * TrustLoginController.getTrustLoginList:57-63）。data 恒 2 键 standard/touch（VERSION_KEYS，行数组见 MembersTrustLoginListRow）。
 * 证据：{@code AdminTrustLoginListService.getTrustLoginList}（:56-59）= sanitizeRoot(loadMergeAndPersist, false)；
 * {@code loadMergeAndPersist}（:92-118）——Redis trustlogin_config_{companyId} 空 → 写默认模板；
 * 非空 → merge 缺 type 行/extra_config 后写回（**读触发写**）；Redis 读写失败容忍（log warn）。
 * 失败（嵌入 422）：信任登录配置初始化失败（序列化）。副作用：Redis 配置写回。
 * @Activated(routeAlias="member.trustlogin.list")。
 */
@Schema(name = "MembersTrustLoginListSuccessEnvelope")
public class MembersTrustLoginListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "信任登录配置（恒 2 键）")
	public MembersTrustLoginListDataDoc data;

	/** data（恒 2 键 standard/touch）。证据：TrustLoginConfigSupport.sanitizeRoot:121-132 + VERSION_KEYS:33。 */
	@Schema(name = "MembersTrustLoginListData")
	public static class MembersTrustLoginListDataDoc {

		@Schema(description = "standard 版配置行（默认 [weixin]；缺 type 行自动补默认）")
		public List<MembersTrustLoginListRowDoc> standard;

		@Schema(description = "touch 版配置行（默认 [weixin,apple,google,facebook,line]；缺 type 行自动补默认）")
		public List<MembersTrustLoginListRowDoc> touch;
	}
}