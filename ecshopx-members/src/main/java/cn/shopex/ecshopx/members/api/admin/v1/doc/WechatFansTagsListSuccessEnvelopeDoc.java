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
 * 仅 OpenAPI 文档；微信标签列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(list)}，
 * WechatFansTagsController.getWxtagList:656-665）。data 为数组，每行恒 3 键 tag_id/tag_name/total
 * （{@code WechatFansTagsListService.getWxtagList} → {@code WechatTagsMapper.selectTagsWithBindCount}，
 * WHERE authorizer_appid=JWT appid AND company_id=JWT company_id，GROUP BY tag_id；纯本地读，不调微信）。
 * JWT authorizer_appid 缺失/空白 → service 归一为 null → SQL {@code authorizer_appid = NULL} 永不匹配 → data 恒 []。
 * @Activated(routeAlias="wxTags.list")。
 */
@Schema(name = "WechatFansTagsListSuccessEnvelope")
public class WechatFansTagsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签行数组（每行 3 键 tag_id/tag_name/total；可为空数组；无绑定公众号时恒 []）")
	public List<WechatFansTagsListRowDoc> data;
}