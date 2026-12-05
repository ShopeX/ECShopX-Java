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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 设计师方案详情成功信封（标准 ApiResult，front KuController.desginWorkDetail）。
 * 证据：{@code KujialeDesignerWorksDetailService.getDetail}——
 * **查无方案 → {basicInfo:[],levelinfo:[],picinfo:[]}（3 键空数组形态，HTTP 200 非错误）**；
 * 命中 → basicInfo=25 键对象（含 design_mesh_url 派生）、levelinfo=户型行数组（id 升序，无则 []）、
 * picinfo=渲染图行数组（id 升序；非空时另附 **web_view_url=false 恒布尔**；首个 pano 且 pic_type 非 0 的图片链接
 * 替换 www.kujiale.com → pano53.p.kujiale.com 并回写 picinfo[0].pano_link 与 basicInfo.design_pano_url）、
 * taginfo=标签行数组（id 升序，无则 []）。
 * **副作用：命中时 view_count+1（UPDATE，异常仅记日志不影响响应；返回的 basicInfo 为更新前读值）**。
 */
@Schema(name = "KujialeFrontDesignDetailSuccessEnvelope")
public class KujialeFrontDesignDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "方案详情（命中 4-5 键；查无 3 键空数组）")
	public KujialeFrontDesignDetailDataDoc data;

	@Schema(name = "KujialeFrontDesignDetailData")
	public static class KujialeFrontDesignDetailDataDoc {

		@Schema(description = "方案基础信息 25 键对象（KujialeFrontWorksBasicInfo）；查无 → []",
				oneOf = {KujialeFrontWorksBasicInfoDoc.class})
		public Object basicInfo;

		@ArraySchema(arraySchema = @Schema(description = "户型行数组（10 键；id 升序；无 → []）"),
				schema = @Schema(implementation = KujialeFrontWorksLevelDoc.class))
		public List<KujialeFrontWorksLevelDoc> levelinfo;

		@ArraySchema(arraySchema = @Schema(description = "渲染图行数组（12 键；id 升序；首行 pano_link 可能被替换；无 → []）"),
				schema = @Schema(implementation = KujialeFrontWorksPicDoc.class))
		public List<KujialeFrontWorksPicDoc> picinfo;

		@ArraySchema(arraySchema = @Schema(description = "标签行数组（9 键；id 升序；**仅命中时存在本键**；无标签 → []）"),
				schema = @Schema(implementation = KujialeFrontWorksTagDoc.class))
		public List<KujialeFrontWorksTagDoc> taginfo;

		@Schema(description = "web 全景标记（**仅 picinfo 非空时存在**；恒 false）", example = "false")
		public Boolean web_view_url;
	}
}