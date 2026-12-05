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

package cn.shopex.ecshopx.im.api.front.v1.doc;

import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorGetSuccessEnvelopeDoc.ImMeiqiaDistributorRowDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaGetSuccessEnvelopeDoc.ImMeiqiaGetDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 获取店铺美洽客服配置成功信封（标准 ApiResult，im front ImController.getDistributorMeiQiaSetting）。
 * 证据：{@code MeiqiaConfigService.getDistributorMeiQia}——**data 双形态**：
 * 公司 is_distributor_open=true 且店铺配置存在（Redis im:meiqia:distributor:{companyId}:{path 前导数字}）→
 * 存储 JSON 透传 + meiqia_url 修补（非 map → 默认 6 键；map → 各值 String.valueOf trim、null → ""，固定 6 键 putIfAbsent，
 * **其余存储键保留**），保存端点仅写 channel/meiqia_url 两键；
 * 公司开关非 true / 店铺配置缺失 / 解析失败 → **公司配置兜底**（getInfo 4 键，**无错误**，区别 admin 端点的前置 422）。
 * 行 schema 复用同源 admin {@link ImMeiqiaDistributorRowDoc} / {@link ImMeiqiaGetDataDoc}。只读。
 */
@Schema(name = "ImFrontMeiqiaDistributorGetSuccessEnvelope")
public class ImFrontMeiqiaDistributorGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "店铺配置（2 键；meiqia_url 6 键补齐+存储 extras 保留）或公司配置兜底（4 键；开关关/无店铺配置/解析失败）",
			oneOf = {ImMeiqiaDistributorRowDoc.class, ImMeiqiaGetDataDoc.class})
	public Object data;
}