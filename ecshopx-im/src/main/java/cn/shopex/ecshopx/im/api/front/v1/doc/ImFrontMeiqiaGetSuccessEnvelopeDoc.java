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

import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaGetSuccessEnvelopeDoc.ImMeiqiaGetDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 获取 im（美洽）配置成功信封（标准 ApiResult，im front ImController.meiqiaInfo）。
 * 证据：{@code MeiqiaConfigService.getInfo}——Redis im:meiqia:{companyId}；空/解析失败/null → 默认
 * {channel:"single",meiqia_url:{common/wxapp/h5/app/aliapp/pc:""},is_open:false,is_distributor_open:false}；
 * 命中 → normalizeInfo：meiqia_url 非 map → 默认 6 键；map → 固定 6 键（null → ""，trim）；
 * is_open/is_distributor_open 缺失/null → false，否则布尔归一（Boolean TRUE 或字符串严格 "true" → true）；channel 存储值透传。
 * data schema 复用同源 admin {@link ImMeiqiaGetDataDoc}（同一 Service 同一 Redis key）。只读。
 */
@Schema(name = "ImFrontMeiqiaGetSuccessEnvelope")
public class ImFrontMeiqiaGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "美洽配置（4 键；meiqia_url 固定 6 端字符串键；is_open/is_distributor_open 布尔归一）")
	public ImMeiqiaGetDataDoc data;
}